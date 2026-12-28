/**
 * PBrain Firebase Authentication + UID-Isolated Non-Destructive Cloud Sync
 *
 * Security & Correctness Guarantees:
 * 1. Strict Firebase UID-first snapshot isolation (prevents cross-account data/avatar leakage)
 * 2. Timestamped pre-migration local backup (`pbrain_pre_migration_backups_v1`) with list & restore helpers
 * 3. Merges unowned offline progress on re-sign-in while respecting `resetEpochMillis`
 * 4. Full 23-field progress coverage + live `savedItems` sync with deletion tombstones
 * 5. Handles Email/Password, Registration (displayName race-safe), Password Reset, and Google Sign-In
 * 6. Surfaces embedded iframe popup/redirect restrictions clearly without silent failures
 */

const PBrainAuth = (() => {
  const UID_SNAPSHOT_PREFIX = "pbrain_uid_snapshot_v1_";
  const PRE_MIGRATION_BACKUPS_KEY = "pbrain_pre_migration_backups_v1";
  const SAFE_ACCOUNT_SNAPSHOTS_KEY = "pbrain_account_snapshots_v2";
  const SYNC_DEBOUNCE_MS = 4000;
  const MAX_TOMBSTONES = 200;
  const MAX_BATCH_OPS = 400;

  let app = null;
  let auth = null;
  let db = null;
  let currentUser = null;
  let readyResolved = false;
  let readyPromise = null;
  let syncTimer = null;
  let lastAuthError = "";
  let pendingRegistrationName = "";
  let pendingRegistrationUid = null;
  let registrationInProgress = false;
  let sessionExpiredNotice = "";
  let authHandlingExpired = false;
  let voluntarySignOutInProgress = false;
  let lastSyncedUid = null;
  let lastSyncedProfileSig = "";
  let lastSyncedProgressSig = "";
  let lastSyncedSavedItemSigs = new Map();
  let lastSyncedTombstones = new Set();
  let pendingOfflineSync = false;
  let onlineListenerBound = false;
  const INTERVIEW_STORAGE_KEY = "pbrain_interview_progress_v1";
  const MIN_PASSWORD_LENGTH = 6;
  const RECOMMENDED_PASSWORD_LENGTH = 8;

  function validateEmail(emailRaw) {
    const email = String(emailRaw || "").trim();
    if (!email) return { ok: false, email: "", error: "Please enter your email address." };
    if (email.length > 160 || !/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email)) {
      return { ok: false, email, error: "Please enter a valid email address (for example, name@example.com)." };
    }
    return { ok: true, email, error: "" };
  }

  function evaluatePasswordStrength(passwordRaw) {
    const pw = String(passwordRaw || "");
    let score = 0;
    const checks = {
      length: pw.length >= RECOMMENDED_PASSWORD_LENGTH,
      upper: /[A-Z]/.test(pw),
      lower: /[a-z]/.test(pw),
      number: /\d/.test(pw),
      symbol: /[^A-Za-z0-9]/.test(pw)
    };
    if (pw.length >= MIN_PASSWORD_LENGTH) score += 1;
    if (checks.length) score += 1;
    if (checks.upper && checks.lower) score += 1;
    if (checks.number) score += 1;
    if (checks.symbol) score += 1;
    const level = pw.length === 0 ? "none" : score <= 1 ? "weak" : score === 2 ? "fair" : score === 3 ? "good" : "strong";
    const label = level === "none" ? "" : level === "weak" ? "Weak" : level === "fair" ? "Fair" : level === "good" ? "Good" : "Strong";
    return { score, level, label, checks };
  }

  function validatePassword(passwordRaw, options = {}) {
    const minLen = Number(options.minLength || MIN_PASSWORD_LENGTH);
    const pw = String(passwordRaw || "");
    if (!pw) return { ok: false, error: "Please enter a password." };
    if (pw.length < minLen) {
      return { ok: false, error: `Password must be at least ${minLen} characters long.` };
    }
    if (pw.length > 128) {
      return { ok: false, error: "Password must be 128 characters or fewer." };
    }
    return { ok: true, error: "" };
  }

  function isTokenExpiredError(err) {
    const code = err && err.code ? String(err.code) : "";
    return code === "auth/user-token-expired" ||
      code === "auth/id-token-expired" ||
      code === "auth/id-token-revoked" ||
      code === "auth/user-disabled" ||
      code === "auth/user-not-found";
  }

  function stableContentSig(obj) {
    if (!obj || typeof obj !== "object") return "";
    const copy = {};
    Object.keys(obj).sort().forEach(k => {
      if (k === "updatedAt" || k === "localUpdatedAt") return;
      copy[k] = obj[k];
    });
    try {
      return JSON.stringify(copy);
    } catch (_) {
      return "";
    }
  }

  function resetSyncSignatures() {
    lastSyncedUid = null;
    lastSyncedProfileSig = "";
    lastSyncedProgressSig = "";
    lastSyncedSavedItemSigs = new Map();
    lastSyncedTombstones = new Set();
    pendingOfflineSync = false;
  }

  function isBrowserOffline() {
    return typeof navigator !== "undefined" && navigator.onLine === false;
  }

  async function commitWriteOps(ops) {
    if (!ops.length) return { committed: 0, deletes: 0, usedBatch: false };
    let writes = 0;
    let deletes = 0;
    ops.forEach(op => {
      if (op.type === "delete") deletes++;
      else writes++;
    });

    if (db && typeof db.batch === "function") {
      let batches = 0;
      for (let i = 0; i < ops.length; i += MAX_BATCH_OPS) {
        const chunk = ops.slice(i, i + MAX_BATCH_OPS);
        const batch = db.batch();
        for (const op of chunk) {
          if (op.type === "delete") batch.delete(op.ref);
          else batch.set(op.ref, op.data, op.options || { merge: false });
        }
        await batch.commit();
        batches++;
      }
      return { committed: writes, deletes, usedBatch: batches > 0 };
    }

    await Promise.all(ops.map(op => (
      op.type === "delete"
        ? op.ref.delete().catch(() => {})
        : op.ref.set(op.data, op.options || { merge: false })
    )));
    return { committed: writes, deletes, usedBatch: false };
  }

  function generateUniqueUserId() {
    const hex = () => {
      if (typeof crypto !== "undefined" && crypto.getRandomValues) {
        const buf = new Uint16Array(2);
        crypto.getRandomValues(buf);
        return Array.from(buf, n => n.toString(16).toUpperCase().padStart(4, "0")).join("-");
      }
      return `${Math.floor(1000 + Math.random() * 9000)}-${Math.floor(1000 + Math.random() * 9000)}`;
    };
    return `PB-${hex()}`;
  }

  function isEmbeddedIframe() {
    try {
      return typeof window !== "undefined" && window.self !== window.top;
    } catch (_) {
      return true;
    }
  }

  function formatAuthError(err) {
    const code = err && err.code ? String(err.code) : "";
    if (code === "auth/popup-blocked") {
      return isEmbeddedIframe()
        ? "Popup was blocked in this embedded preview frame. Open PBrain in a full browser tab for Google Sign-In, or sign in with Email & Password."
        : "Browser blocked the Google Sign-In popup. Please allow popups for this site and try again.";
    }
    if (code === "auth/popup-closed-by-user" || code === "auth/cancelled-popup-request") {
      return "Google Sign-In window was closed before completing authentication.";
    }
    if (code === "auth/operation-not-supported-in-this-environment") {
      return "Google popup/redirect sign-in is unsupported in this embedded environment. Open in a full browser tab or use Email & Password.";
    }
    if (code === "auth/operation-not-allowed") {
      return "This sign-in method is not enabled in Firebase Authentication Console yet.";
    }
    if (code === "auth/unauthorized-domain") {
      return "This domain is not yet added to Firebase Authentication Authorized Domains.";
    }
    if (code === "auth/invalid-email") {
      return "Please enter a valid email address.";
    }
    if (code === "auth/invalid-credential" || code === "auth/wrong-password" || code === "auth/user-not-found") {
      return "Invalid email or password. Please verify your credentials or reset your password.";
    }
    if (code === "auth/email-already-in-use") {
      return "An account with this email already exists. Try signing in instead.";
    }
    if (code === "auth/account-exists-with-different-credential") {
      return "An account already exists with this email using a different sign-in method. Sign in with your original method.";
    }
    if (code === "auth/weak-password") {
      return "Password is too weak. Use at least 6 characters with a mix of letters and numbers.";
    }
    if (code === "auth/too-many-requests") {
      return "Too many attempts. For your security, please wait a few minutes and try again.";
    }
    if (code === "auth/network-request-failed") {
      return "Network error while contacting authentication servers. Check your internet connection and try again.";
    }
    if (code === "auth/user-disabled") {
      return "This account has been disabled. Please contact support for assistance.";
    }
    if (code === "auth/user-token-expired" || code === "auth/id-token-expired" || code === "auth/id-token-revoked") {
      return "Your session expired. Please sign in again to continue.";
    }
    if (code === "auth/requires-recent-login") {
      return "For your security, please re-enter your credentials to confirm this action.";
    }
    if (code === "auth/missing-password") {
      return "Please enter your password.";
    }
    if (code === "auth/invalid-login-credentials") {
      return "Invalid email or password. Please verify your credentials or reset your password.";
    }
    const rawMsg = err && err.message ? String(err.message) : "";
    if (!rawMsg || /api[_-]?key|token|password|firebase:\s*error/i.test(rawMsg)) {
      return "Authentication failed. Please check your details and try again.";
    }
    return rawMsg;
  }

  function mergeUniqueStrings(a, b) {
    return Array.from(new Set([...(Array.isArray(a) ? a : []), ...(Array.isArray(b) ? b : [])].map(String)));
  }

  function mergeUniqueNumbers(a, b) {
    return Array.from(new Set([...(Array.isArray(a) ? a : []), ...(Array.isArray(b) ? b : [])].map(Number).filter(Number.isFinite)));
  }

  function mergeQuizScoresByKey(localMap, cloudMap) {
    const out = {};
    const allKeys = new Set([...Object.keys(cloudMap || {}), ...Object.keys(localMap || {})]);
    for (const key of allKeys) {
      const c = cloudMap && cloudMap[key];
      const l = localMap && localMap[key];
      if (!c) { out[key] = l; continue; }
      if (!l) { out[key] = c; continue; }
      const cAt = Number(c.lastAttemptAtMillis || 0);
      const lAt = Number(l.lastAttemptAtMillis || 0);
      const newer = lAt >= cAt ? l : c;
      out[key] = {
        ...newer,
        bestScorePercent: Math.max(Number(c.bestScorePercent || 0), Number(l.bestScorePercent || 0)),
        attemptsCount: Math.max(Number(c.attemptsCount || 0), Number(l.attemptsCount || 0))
      };
    }
    return out;
  }

  function normalizeQuizHistoryEntry(item, fallbackIdx) {
    if (!item || typeof item !== "object") return null;
    const copy = { ...item };
    if (copy.timestampMillis == null && copy.date == null) {
      copy.legacyOrder = fallbackIdx;
    }
    return copy;
  }

  function mergeQuizHistory(localHist, cloudHist) {
    const lList = (Array.isArray(localHist) ? localHist : []).map((x, idx) => normalizeQuizHistoryEntry(x, `l_${idx}`)).filter(Boolean);
    const cList = (Array.isArray(cloudHist) ? cloudHist : []).map((x, idx) => normalizeQuizHistoryEntry(x, `c_${idx}`)).filter(Boolean);
    const combined = [...lList, ...cList];
    const seen = new Set();
    const deduped = [];
    for (const item of combined) {
      const tsPart = item.timestampMillis || item.date || item.legacyOrder || "";
      const sig = `${item.subject || ""}|${item.score || 0}|${item.total || 0}|${tsPart}`;
      if (seen.has(sig)) continue;
      seen.add(sig);
      const clean = { ...item };
      delete clean.legacyOrder;
      deduped.push(clean);
      if (deduped.length >= 100) break;
    }
    return deduped;
  }

  function mergeRecentActivity(localList, cloudList) {
    const combined = [...(Array.isArray(localList) ? localList : []), ...(Array.isArray(cloudList) ? cloudList : [])];
    const byKey = new Map();
    for (const item of combined) {
      if (!item || typeof item !== "object") continue;
      const key = item.id || `${item.title || ""}_${item.timestampMillis || 0}`;
      const existing = byKey.get(key);
      if (!existing || Number(item.timestampMillis || 0) >= Number(existing.timestampMillis || 0)) {
        byKey.set(key, item);
      }
    }
    return Array.from(byKey.values())
      .sort((a, b) => Number(b.timestampMillis || 0) - Number(a.timestampMillis || 0))
      .slice(0, 25);
  }

  function mergeTelemetry(localT, cloudT) {
    const l = localT || {};
    const c = cloudT || {};
    const perLangTotal = { ...(c.perLanguageTotalRuns || {}) };
    for (const [k, v] of Object.entries(l.perLanguageTotalRuns || {})) {
      perLangTotal[k] = Math.max(Number(perLangTotal[k] || 0), Number(v || 0));
    }
    const perLangSucc = { ...(c.perLanguageSuccessfulRuns || {}) };
    for (const [k, v] of Object.entries(l.perLanguageSuccessfulRuns || {})) {
      perLangSucc[k] = Math.max(Number(perLangSucc[k] || 0), Number(v || 0));
    }
    return {
      totalProgramsExecuted: Math.max(Number(c.totalProgramsExecuted || 0), Number(l.totalProgramsExecuted || 0)),
      successfulPrograms: Math.max(Number(c.successfulPrograms || 0), Number(l.successfulPrograms || 0)),
      failedPrograms: Math.max(Number(c.failedPrograms || 0), Number(l.failedPrograms || 0)),
      totalPracticeSeconds: Math.max(Number(c.totalPracticeSeconds || 0), Number(l.totalPracticeSeconds || 0)),
      perLanguageTotalRuns: perLangTotal,
      perLanguageSuccessfulRuns: perLangSucc,
      activeDatesIso: mergeUniqueStrings(c.activeDatesIso, l.activeDatesIso),
      quizAttemptsCount: Math.max(Number(c.quizAttemptsCount || 0), Number(l.quizAttemptsCount || 0)),
      quizScoreSumPercent: Math.max(Number(c.quizScoreSumPercent || 0), Number(l.quizScoreSumPercent || 0)),
      solvedPracticeIds: mergeUniqueStrings(c.solvedPracticeIds, l.solvedPracticeIds),
      recentActivity: mergeRecentActivity(l.recentActivity, c.recentActivity)
    };
  }

  function mergeTombstoneMaps(localMap, cloudMap) {
    const merged = {};
    for (const [id, ts] of [...Object.entries(cloudMap || {}), ...Object.entries(localMap || {})]) {
      const n = Number(ts || 0);
      if (id && Number.isFinite(n) && n > 0) {
        merged[id] = Math.max(Number(merged[id] || 0), n);
      }
    }
    const sorted = Object.entries(merged).sort((a, b) => b[1] - a[1]).slice(0, MAX_TOMBSTONES);
    return Object.fromEntries(sorted);
  }

  function mergeSavedItemArray(localArr, cloudArr, tombstones = {}, keyField = "id") {
    const byId = new Map();
    for (const item of [...(Array.isArray(cloudArr) ? cloudArr : []), ...(Array.isArray(localArr) ? localArr : [])]) {
      if (!item || !item[keyField]) continue;
      const id = String(item[keyField]);
      const itemUpdatedAt = Number(item.updatedAt || 0);
      const deletedAt = Number(tombstones[id] || 0);
      if (deletedAt > itemUpdatedAt) {
        continue;
      }
      const prev = byId.get(id);
      if (!prev || itemUpdatedAt >= Number(prev.updatedAt || 0)) {
        byId.set(id, item);
      }
    }
    return Array.from(byId.values()).sort((a, b) => Number(b.updatedAt || 0) - Number(a.updatedAt || 0));
  }

  function markSavedItemDeleted(itemId) {
    if (!itemId || typeof appState === "undefined") return;
    if (!appState.deletedSavedItemIds || typeof appState.deletedSavedItemIds !== "object" || Array.isArray(appState.deletedSavedItemIds)) {
      appState.deletedSavedItemIds = {};
    }
    appState.deletedSavedItemIds[String(itemId)] = Date.now();
    appState.deletedSavedItemIds = mergeTombstoneMaps(appState.deletedSavedItemIds, {});
  }

  function hasMeaningfulLocalProgress(state) {
    if (!state) return false;
    return (
      (state.completedTrackIds && state.completedTrackIds.length > 0) ||
      (state.completedLessonIds && state.completedLessonIds.length > 0) ||
      (state.solvedDsaNumbers && state.solvedDsaNumbers.length > 0) ||
      (state.completedDsaTopicIds && state.completedDsaTopicIds.length > 0) ||
      (state.solvedPracticeIds && state.solvedPracticeIds.length > 0) ||
      (state.completedCampusTopicIds && state.completedCampusTopicIds.length > 0) ||
      (state.completedMissions && state.completedMissions.length > 0) ||
      (state.completedCyberTopicIds && state.completedCyberTopicIds.length > 0) ||
      (state.ranAlgoIds && state.ranAlgoIds.length > 0) ||
      (state.savedHtmlPages && state.savedHtmlPages.length > 0) ||
      (state.savedSandboxScripts && state.savedSandboxScripts.length > 0) ||
      (state.cyberStudyNotes && state.cyberStudyNotes.length > 0) ||
      (state.quizHistory && state.quizHistory.length > 0) ||
      (state.telemetry && Number(state.telemetry.totalProgramsExecuted || 0) > 0)
    );
  }

  function createTimestampedPreMigrationBackup(targetUid) {
    if (typeof localStorage === "undefined" || typeof appState === "undefined") return null;
    if (!hasMeaningfulLocalProgress(appState)) return null;
    try {
      const safePrivacy = appState.privacySettings ? {
        hideEmailInHeader: !!appState.privacySettings.hideEmailInHeader,
        privateActivityMode: !!appState.privacySettings.privateActivityMode,
        telemetryEnabled: appState.privacySettings.telemetryEnabled !== false
      } : {};
      const entry = {
        createdAtIso: new Date().toISOString(),
        timestampMillis: Date.now(),
        targetUid: String(targetUid || ""),
        payload: { ...JSON.parse(JSON.stringify(appState)), historyStack: [], privacySettings: safePrivacy }
      };
      const existing = JSON.parse(localStorage.getItem(PRE_MIGRATION_BACKUPS_KEY) || "[]");
      const list = Array.isArray(existing) ? [entry, ...existing].slice(0, 5) : [entry];
      localStorage.setItem(PRE_MIGRATION_BACKUPS_KEY, JSON.stringify(list));
      return entry;
    } catch (_) {
      return null;
    }
  }

  function listPreMigrationBackups() {
    if (typeof localStorage === "undefined") return [];
    try {
      const raw = JSON.parse(localStorage.getItem(PRE_MIGRATION_BACKUPS_KEY) || "[]");
      return Array.isArray(raw) ? raw : [];
    } catch (_) {
      return [];
    }
  }

  function sanitizeAvatarUrl(raw) {
    if (typeof PBrainProfile !== "undefined" && typeof PBrainProfile.sanitizeAvatarDataUrl === "function") {
      return PBrainProfile.sanitizeAvatarDataUrl(raw);
    }
    if (typeof raw !== "string") return null;
    const val = raw.trim();
    if (!val || val.length > 220000) return null;
    return /^data:image\/(jpeg|png|webp);base64,[A-Za-z0-9+/=]+$/.test(val) ? val : null;
  }

  function filterValidSavedItems(list) {
    if (!Array.isArray(list)) return [];
    return list.filter(it => it && typeof it === "object" && !Array.isArray(it) && typeof it.id === "string" && it.id.length <= 80);
  }

  async function restorePreMigrationBackup(indexOrTimestamp) {
    const backups = listPreMigrationBackups();
    const chosen = typeof indexOrTimestamp === "number" && indexOrTimestamp < backups.length
      ? backups[indexOrTimestamp]
      : backups.find(b => Number(b.timestampMillis) === Number(indexOrTimestamp));
    if (!chosen || !chosen.payload || typeof chosen.payload !== "object" || Array.isArray(chosen.payload) || typeof appState === "undefined") {
      return { ok: false, message: "Selected pre-migration backup was not found." };
    }
    createTimestampedPreMigrationBackup(currentUser ? currentUser.uid : "restore_safety");
    mergeProgressObjects(appState, chosen.payload, true);
    if (Array.isArray(chosen.payload.savedHtmlPages)) {
      appState.savedHtmlPages = mergeSavedItemArray(appState.savedHtmlPages, filterValidSavedItems(chosen.payload.savedHtmlPages), appState.deletedSavedItemIds, "id");
    }
    if (Array.isArray(chosen.payload.savedSandboxScripts)) {
      appState.savedSandboxScripts = mergeSavedItemArray(appState.savedSandboxScripts, filterValidSavedItems(chosen.payload.savedSandboxScripts), appState.deletedSavedItemIds, "id");
    }
    if (Array.isArray(chosen.payload.cyberStudyNotes)) {
      appState.cyberStudyNotes = mergeSavedItemArray(appState.cyberStudyNotes, filterValidSavedItems(chosen.payload.cyberStudyNotes), appState.deletedSavedItemIds, "id");
    }
    if (currentUser) saveUidLocalSnapshot(currentUser.uid);
    if (typeof saveAppState === "function") saveAppState();
    if (currentUser && db) {
      await pushCloudProgress().catch(() => {});
    }
    return { ok: true, restoredFrom: chosen.createdAtIso };
  }

  function saveSafeAccountSnapshot(uid) {
    if (typeof localStorage === "undefined" || typeof appState === "undefined") return;
    try {
      const raw = localStorage.getItem(SAFE_ACCOUNT_SNAPSHOTS_KEY);
      const map = raw ? JSON.parse(raw) : {};
      const snap = {
        firebaseUid: uid || appState.firebaseUid || null,
        userId: appState.userId,
        studentName: appState.studentName,
        studentEmail: appState.studentEmail,
        college: appState.college,
        degree: appState.degree,
        targetRole: appState.targetRole,
        bio: appState.bio,
        learningGoal: appState.learningGoal,
        avatarDataUrl: appState.avatarDataUrl || null,
        updatedAt: Date.now()
      };
      const effectiveUid = uid || appState.firebaseUid;
      if (effectiveUid) {
        map[`uid:${effectiveUid}`] = snap;
      } else if (appState.studentEmail && appState.studentEmail !== "student@pbrain.dev") {
        map[`local_email:${String(appState.studentEmail).trim().toLowerCase()}`] = snap;
      }
      localStorage.setItem(SAFE_ACCOUNT_SNAPSHOTS_KEY, JSON.stringify(map));
    } catch (_) {}
  }

  function restoreSafeAccountSnapshot(uid, email) {
    if (typeof localStorage === "undefined" || typeof appState === "undefined") return false;
    try {
      const raw = localStorage.getItem(SAFE_ACCOUNT_SNAPSHOTS_KEY);
      if (!raw) return false;
      const map = JSON.parse(raw);
      const uKey = uid ? `uid:${uid}` : "";
      const eKey = email && email !== "student@pbrain.dev" ? `local_email:${String(email).trim().toLowerCase()}` : "";
      const snap = (uKey && map[uKey]) || null;
      const fallbackEmailSnap = (!snap && eKey && map[eKey] && (!map[eKey].firebaseUid || map[eKey].firebaseUid === uid))
        ? map[eKey] : null;
      const chosen = snap || fallbackEmailSnap;
      if (!chosen) return false;
      if (chosen.userId && chosen.userId !== "PB-6BB7-24D5") appState.userId = chosen.userId;
      const safeChosenAvatar = sanitizeAvatarUrl(chosen.avatarDataUrl);
      if (safeChosenAvatar) appState.avatarDataUrl = safeChosenAvatar;
      if (chosen.college && typeof chosen.college === "string") appState.college = chosen.college.slice(0, 160);
      if (chosen.degree && typeof chosen.degree === "string") appState.degree = chosen.degree.slice(0, 120);
      if (chosen.targetRole && typeof chosen.targetRole === "string") appState.targetRole = chosen.targetRole.slice(0, 120);
      if (chosen.bio && typeof chosen.bio === "string") appState.bio = chosen.bio.slice(0, 500);
      if (chosen.learningGoal && typeof chosen.learningGoal === "string") appState.learningGoal = chosen.learningGoal.slice(0, 300);
      return true;
    } catch (_) {
      return false;
    }
  }

  function saveUidLocalSnapshot(uid) {
    if (!uid || typeof localStorage === "undefined" || typeof appState === "undefined") return;
    try {
      const copy = { ...JSON.parse(JSON.stringify(appState)), historyStack: [] };
      localStorage.setItem(`${UID_SNAPSHOT_PREFIX}${uid}`, JSON.stringify(copy));
      saveSafeAccountSnapshot(uid);
    } catch (_) {}
  }

  function resetAllProgressFields(options = {}) {
    if (typeof appState === "undefined") return;
    appState.completedTrackIds = [];
    appState.completedLessonIds = [];
    appState.lastOpenedLessonByTrack = {};
    appState.bookmarkedTrackIds = [];
    appState.completedMilestones = [];
    appState.solvedDsaNumbers = [];
    appState.completedDsaTopicIds = [];
    appState.completedDsaNotesQuestionIds = [];
    appState.bookmarkedDsaNotesQuestionIds = [];
    appState.completedDsaNotesTopicIds = [];
    appState.ranAlgoIds = [];
    appState.exploredJavaFrameworkIds = [];
    appState.completedMissions = [];
    appState.completedCyberTopicIds = [];
    appState.completedCyberToolIds = [];
    appState.completedCyberLinuxIds = [];
    appState.completedCyberNetworkIds = [];
    appState.completedCyberCryptoIds = [];
    appState.reviewedCyberQaIds = [];
    appState.solvedPracticeIds = [];
    appState.completedCampusTopicIds = [];
    appState.cyberBestQuizPct = 0;
    appState.quizScore = 0;
    appState.quizHistory = [];
    appState.quizScoresByKey = {};
    appState.activities = [];
    if (options.clearSavedItems) {
      for (const list of [appState.savedHtmlPages, appState.savedSandboxScripts, appState.cyberStudyNotes]) {
        for (const it of (list || [])) {
          if (it && it.id) markSavedItemDeleted(it.id);
        }
      }
      appState.savedHtmlPages = [];
      appState.savedSandboxScripts = [];
      appState.cyberStudyNotes = [];
    }
    if (typeof PBrainProfile !== "undefined" && PBrainProfile.ensureStateShape) {
      appState.telemetry = undefined;
      PBrainProfile.ensureStateShape();
    } else {
      appState.telemetry = {
        totalProgramsExecuted: 0, successfulPrograms: 0, failedPrograms: 0, totalPracticeSeconds: 0,
        perLanguageTotalRuns: {}, perLanguageSuccessfulRuns: {}, activeDatesIso: [],
        quizAttemptsCount: 0, quizScoreSumPercent: 0, solvedPracticeIds: [], recentActivity: []
      };
    }
    if (options.stampResetEpoch) {
      appState.resetEpochMillis = Date.now();
    }
  }

  function resetActiveStateToCleanDefaults() {
    if (typeof appState === "undefined" || typeof defaultAppState === "undefined") return;
    const preservedPin = appState.privacySettings ? {
      securityPinEnabled: !!appState.privacySettings.securityPinEnabled,
      securityPinHash: appState.privacySettings.securityPinHash || ""
    } : { securityPinEnabled: false, securityPinHash: "" };
    const clean = JSON.parse(JSON.stringify(defaultAppState));
    for (const k of Object.keys(appState)) delete appState[k];
    Object.assign(appState, clean, {
      userId: generateUniqueUserId(),
      firebaseUid: null,
      isLoggedIn: false,
      localMigratedAt: null,
      resetEpochMillis: 0,
      localUpdatedAt: 0,
      deletedSavedItemIds: {},
      historyStack: []
    });
    if (typeof PBrainProfile !== "undefined" && PBrainProfile.ensureStateShape) {
      PBrainProfile.ensureStateShape();
      appState.privacySettings.securityPinEnabled = preservedPin.securityPinEnabled;
      appState.privacySettings.securityPinHash = preservedPin.securityPinHash;
    }
  }

  function sanitizeSnapshotObject(raw) {
    if (!raw || typeof raw !== "object" || Array.isArray(raw)) return null;
    const forbidden = new Set(["__proto__", "constructor", "prototype"]);
    const out = {};
    for (const k of Object.keys(raw)) {
      if (forbidden.has(k)) continue;
      out[k] = raw[k];
    }
    return out;
  }

  function loadUidLocalSnapshotIfPresent(uid) {
    if (!uid || typeof localStorage === "undefined" || typeof appState === "undefined") return false;
    try {
      const raw = localStorage.getItem(`${UID_SNAPSHOT_PREFIX}${uid}`);
      if (!raw) return false;
      const parsed = sanitizeSnapshotObject(JSON.parse(raw));
      if (!parsed) return false;
      // Reject mismatched UID snapshots to prevent cross-account data leakage
      if (parsed.firebaseUid && String(parsed.firebaseUid) !== String(uid)) {
        return false;
      }
      resetActiveStateToCleanDefaults();
      Object.assign(appState, parsed, {
        firebaseUid: uid,
        isLoggedIn: true,
        sessionAuthVersion: 3,
        historyStack: []
      });
      if (typeof PBrainProfile !== "undefined" && PBrainProfile.ensureStateShape) {
        PBrainProfile.ensureStateShape();
      }
      return true;
    } catch (_) {
      return false;
    }
  }

  function clearUidLocalData(uid) {
    if (!uid || typeof localStorage === "undefined") return;
    try {
      localStorage.removeItem(`${UID_SNAPSHOT_PREFIX}${uid}`);
    } catch (_) {}
    try {
      const raw = localStorage.getItem(SAFE_ACCOUNT_SNAPSHOTS_KEY);
      if (raw) {
        const map = JSON.parse(raw);
        if (map && typeof map === "object") {
          delete map[`uid:${uid}`];
          localStorage.setItem(SAFE_ACCOUNT_SNAPSHOTS_KEY, JSON.stringify(map));
        }
      }
    } catch (_) {}
    try {
      const rawIv = localStorage.getItem(INTERVIEW_STORAGE_KEY);
      if (rawIv) {
        const mapIv = JSON.parse(rawIv);
        if (mapIv && typeof mapIv === "object") {
          delete mapIv[`uid:${uid}`];
          localStorage.setItem(INTERVIEW_STORAGE_KEY, JSON.stringify(mapIv));
        }
      }
    } catch (_) {}
    try {
      const rawBak = localStorage.getItem(PRE_MIGRATION_BACKUPS_KEY);
      if (rawBak) {
        const list = JSON.parse(rawBak);
        if (Array.isArray(list)) {
          const filtered = list.filter(b => !b || String(b.targetUid || "") !== String(uid));
          localStorage.setItem(PRE_MIGRATION_BACKUPS_KEY, JSON.stringify(filtered));
        }
      }
    } catch (_) {}
  }

  function mergeProgressObjects(targetState, incoming, allowOverwriteReset = true) {
    if (!targetState || !incoming || typeof incoming !== "object") return;
    if (allowOverwriteReset) {
      const incReset = Number(incoming.resetEpochMillis || 0);
      const tgtReset = Number(targetState.resetEpochMillis || 0);
      const tgtUpdated = Number(targetState.localUpdatedAt || 0);
      if (incReset > tgtReset && tgtUpdated > 0 && tgtUpdated < incReset) {
        resetAllProgressFields({ stampResetEpoch: false });
        targetState.resetEpochMillis = incReset;
      } else if (incReset > tgtReset) {
        targetState.resetEpochMillis = incReset;
      }
    }

    targetState.deletedSavedItemIds = mergeTombstoneMaps(targetState.deletedSavedItemIds, incoming.deletedSavedItemIds);
    targetState.completedTrackIds = mergeUniqueStrings(targetState.completedTrackIds, incoming.completedTrackIds);
    targetState.completedLessonIds = mergeUniqueStrings(targetState.completedLessonIds, incoming.completedLessonIds);
    targetState.lastOpenedLessonByTrack = { ...(incoming.lastOpenedLessonByTrack || {}), ...(targetState.lastOpenedLessonByTrack || {}) };
    targetState.bookmarkedTrackIds = mergeUniqueStrings(targetState.bookmarkedTrackIds, incoming.bookmarkedTrackIds);
    targetState.completedMilestones = mergeUniqueStrings(targetState.completedMilestones, incoming.completedMilestones);
    targetState.solvedDsaNumbers = mergeUniqueNumbers(targetState.solvedDsaNumbers, incoming.solvedDsaNumbers);
    targetState.completedDsaTopicIds = mergeUniqueStrings(targetState.completedDsaTopicIds, incoming.completedDsaTopicIds);
    targetState.completedDsaNotesQuestionIds = mergeUniqueStrings(targetState.completedDsaNotesQuestionIds, incoming.completedDsaNotesQuestionIds);
    targetState.bookmarkedDsaNotesQuestionIds = mergeUniqueStrings(targetState.bookmarkedDsaNotesQuestionIds, incoming.bookmarkedDsaNotesQuestionIds);
    targetState.completedDsaNotesTopicIds = mergeUniqueStrings(targetState.completedDsaNotesTopicIds, incoming.completedDsaNotesTopicIds);
    targetState.ranAlgoIds = mergeUniqueStrings(targetState.ranAlgoIds, incoming.ranAlgoIds);
    targetState.exploredJavaFrameworkIds = mergeUniqueStrings(targetState.exploredJavaFrameworkIds, incoming.exploredJavaFrameworkIds);
    targetState.completedMissions = mergeUniqueStrings(targetState.completedMissions, incoming.completedMissions);
    targetState.completedCyberTopicIds = mergeUniqueStrings(targetState.completedCyberTopicIds, incoming.completedCyberTopicIds);
    targetState.completedCyberToolIds = mergeUniqueStrings(targetState.completedCyberToolIds, incoming.completedCyberToolIds);
    targetState.completedCyberLinuxIds = mergeUniqueStrings(targetState.completedCyberLinuxIds, incoming.completedCyberLinuxIds);
    targetState.completedCyberNetworkIds = mergeUniqueStrings(targetState.completedCyberNetworkIds, incoming.completedCyberNetworkIds);
    targetState.completedCyberCryptoIds = mergeUniqueStrings(targetState.completedCyberCryptoIds, incoming.completedCyberCryptoIds);
    targetState.reviewedCyberQaIds = mergeUniqueStrings(targetState.reviewedCyberQaIds, incoming.reviewedCyberQaIds);
    targetState.solvedPracticeIds = mergeUniqueStrings(targetState.solvedPracticeIds, incoming.solvedPracticeIds);
    targetState.completedCampusTopicIds = mergeUniqueStrings(targetState.completedCampusTopicIds, incoming.completedCampusTopicIds);
    targetState.cyberBestQuizPct = Math.max(Number(targetState.cyberBestQuizPct || 0), Number(incoming.cyberBestQuizPct || 0));
    targetState.quizScore = Math.max(Number(targetState.quizScore || 0), Number(incoming.quizScore || 0));
    targetState.quizHistory = mergeQuizHistory(targetState.quizHistory, incoming.quizHistory);
    targetState.quizScoresByKey = mergeQuizScoresByKey(targetState.quizScoresByKey, incoming.quizScoresByKey);
    targetState.telemetry = mergeTelemetry(targetState.telemetry, incoming.telemetry);
  }

  function buildProgressDocumentPayload() {
    const t = appState.telemetry || {};
    return {
      completedTrackIds: appState.completedTrackIds || [],
      completedLessonIds: appState.completedLessonIds || [],
      lastOpenedLessonByTrack: appState.lastOpenedLessonByTrack || {},
      bookmarkedTrackIds: appState.bookmarkedTrackIds || [],
      completedMilestones: appState.completedMilestones || [],
      solvedDsaNumbers: appState.solvedDsaNumbers || [],
      completedDsaTopicIds: appState.completedDsaTopicIds || [],
      completedDsaNotesQuestionIds: appState.completedDsaNotesQuestionIds || [],
      bookmarkedDsaNotesQuestionIds: appState.bookmarkedDsaNotesQuestionIds || [],
      completedDsaNotesTopicIds: appState.completedDsaNotesTopicIds || [],
      ranAlgoIds: appState.ranAlgoIds || [],
      exploredJavaFrameworkIds: appState.exploredJavaFrameworkIds || [],
      completedMissions: appState.completedMissions || [],
      completedCyberTopicIds: appState.completedCyberTopicIds || [],
      completedCyberToolIds: appState.completedCyberToolIds || [],
      completedCyberLinuxIds: appState.completedCyberLinuxIds || [],
      completedCyberNetworkIds: appState.completedCyberNetworkIds || [],
      completedCyberCryptoIds: appState.completedCyberCryptoIds || [],
      reviewedCyberQaIds: appState.reviewedCyberQaIds || [],
      solvedPracticeIds: appState.solvedPracticeIds || [],
      completedCampusTopicIds: appState.completedCampusTopicIds || [],
      cyberBestQuizPct: Math.max(0, Math.min(100, Math.round(Number(appState.cyberBestQuizPct || 0)))),
      quizScore: Math.max(0, Math.round(Number(appState.quizScore || 0))),
      quizHistory: Array.isArray(appState.quizHistory) ? appState.quizHistory.slice(0, 100) : [],
      quizScoresByKey: appState.quizScoresByKey || {},
      telemetry: {
        totalProgramsExecuted: Math.max(0, Math.round(Number(t.totalProgramsExecuted || 0))),
        successfulPrograms: Math.max(0, Math.round(Number(t.successfulPrograms || 0))),
        failedPrograms: Math.max(0, Math.round(Number(t.failedPrograms || 0))),
        totalPracticeSeconds: Math.max(0, Math.round(Number(t.totalPracticeSeconds || 0))),
        perLanguageTotalRuns: t.perLanguageTotalRuns || {},
        perLanguageSuccessfulRuns: t.perLanguageSuccessfulRuns || {},
        activeDatesIso: Array.isArray(t.activeDatesIso) ? t.activeDatesIso.slice(-1095) : [],
        quizAttemptsCount: Math.max(0, Math.round(Number(t.quizAttemptsCount || 0))),
        quizScoreSumPercent: Math.max(0, Math.round(Number(t.quizScoreSumPercent || 0))),
        solvedPracticeIds: Array.isArray(t.solvedPracticeIds) ? t.solvedPracticeIds.slice(0, 1000) : [],
        recentActivity: Array.isArray(t.recentActivity) ? t.recentActivity.slice(0, 25) : []
      },
      deletedSavedItemIds: mergeTombstoneMaps(appState.deletedSavedItemIds, {}),
      resetEpochMillis: Math.max(0, Math.round(Number(appState.resetEpochMillis || 0))),
      updatedAt: Date.now()
    };
  }

  function collectChangedSavedItemOps(userRef, forceAll = false) {
    if (!userRef) return { ops: [], skipped: 0, nextSigs: new Map(), nextTombstones: new Set() };
    const savedCol = userRef.collection("savedItems");
    const tombstones = appState.deletedSavedItemIds || {};
    const ops = [];
    let skipped = 0;
    const nextSigs = new Map(lastSyncedSavedItemSigs);
    const nextTombstones = new Set(lastSyncedTombstones);

    for (const [id, deletedAt] of Object.entries(tombstones)) {
      if (!id || !deletedAt) continue;
      const docId = String(id);
      if (!forceAll && nextTombstones.has(docId)) {
        skipped++;
        continue;
      }
      ops.push({ type: "delete", ref: savedCol.doc(docId), id: docId });
      nextTombstones.add(docId);
      nextSigs.delete(docId);
    }

    const enqueue = (kind, rawList, buildPayload) => {
      for (const item of (rawList || []).slice(0, 40)) {
        if (!item || !item.id || Number(tombstones[item.id] || 0) > Number(item.updatedAt || 0)) continue;
        const cleanPayload = buildPayload(item);
        const docData = {
          id: cleanPayload.id,
          kind,
          title: cleanPayload.title,
          payload: cleanPayload,
          updatedAt: cleanPayload.updatedAt
        };
        const sig = stableContentSig({ kind, payload: cleanPayload });
        if (!forceAll && nextSigs.get(cleanPayload.id) === sig) {
          skipped++;
          continue;
        }
        ops.push({ type: "set", ref: savedCol.doc(cleanPayload.id), data: docData, options: { merge: false }, id: cleanPayload.id, sig });
        nextSigs.set(cleanPayload.id, sig);
      }
    };

    enqueue("html_page", appState.savedHtmlPages, item => ({
      id: String(item.id).slice(0, 80),
      title: String(item.title || "Web Page").slice(0, 160),
      html: String(item.html || "").slice(0, 60000),
      css: String(item.css || "").slice(0, 40000),
      updatedAt: Math.max(0, Math.round(Number(item.updatedAt || Date.now())))
    }));
    enqueue("sandbox_script", appState.savedSandboxScripts, item => ({
      id: String(item.id).slice(0, 80),
      courseId: String(item.courseId || "").slice(0, 40),
      lang: String(item.lang || "python").slice(0, 32),
      title: String(item.title || "Script").slice(0, 160),
      code: String(item.code || "").slice(0, 50000),
      stdin: String(item.stdin || "").slice(0, 10000),
      updatedAt: Math.max(0, Math.round(Number(item.updatedAt || Date.now())))
    }));
    enqueue("cyber_note", appState.cyberStudyNotes, item => ({
      id: String(item.id).slice(0, 80),
      title: String(item.title || "Cyber Note").slice(0, 160),
      tag: String(item.tag || "General").slice(0, 40),
      content: String(item.content || "").slice(0, 30000),
      isPinned: !!item.isPinned,
      updatedAt: Math.max(0, Math.round(Number(item.updatedAt || Date.now())))
    }));

    return { ops, skipped, nextSigs, nextTombstones };
  }

  async function pushSavedItemsAndDeletes(userRef, options = {}) {
    if (!userRef) return { committed: 0, deletes: 0, skipped: 0 };
    const { ops, skipped, nextSigs, nextTombstones } = collectChangedSavedItemOps(userRef, !!options.force);
    if (skipped > 0 && typeof PBrainApiMonitor !== "undefined" && PBrainApiMonitor.recordFirestoreSkipped) {
      PBrainApiMonitor.recordFirestoreSkipped("diff", skipped);
    }
    if (!ops.length) return { committed: 0, deletes: 0, skipped };
    const res = await commitWriteOps(ops);
    lastSyncedSavedItemSigs = nextSigs;
    lastSyncedTombstones = nextTombstones;
    if (typeof PBrainApiMonitor !== "undefined" && PBrainApiMonitor.recordFirestoreWrite) {
      PBrainApiMonitor.recordFirestoreWrite(res.committed, res.deletes, res.usedBatch, "savedItems");
    }
    return { ...res, skipped };
  }

  async function syncSavedItemsOnSignIn(userRef) {
    const savedCol = userRef.collection("savedItems");
    const snap = await savedCol.get();
    const cloudHtml = [];
    const cloudScripts = [];
    const cloudNotes = [];
    const tombstones = appState.deletedSavedItemIds || {};
    let docCount = 0;

    snap.forEach(doc => {
      docCount++;
      const d = doc.data();
      if (!d || !d.payload) return;
      if (d.id && d.kind) {
        lastSyncedSavedItemSigs.set(String(d.id), stableContentSig({ kind: d.kind, payload: d.payload }));
      }
      if (d.kind === "html_page") cloudHtml.push(d.payload);
      else if (d.kind === "sandbox_script") cloudScripts.push(d.payload);
      else if (d.kind === "cyber_note") cloudNotes.push(d.payload);
    });

    if (typeof PBrainApiMonitor !== "undefined" && PBrainApiMonitor.recordFirestoreRead) {
      PBrainApiMonitor.recordFirestoreRead(Math.max(1, docCount), "savedItems.get");
    }

    appState.savedHtmlPages = mergeSavedItemArray(appState.savedHtmlPages, cloudHtml, tombstones, "id");
    appState.savedSandboxScripts = mergeSavedItemArray(appState.savedSandboxScripts, cloudScripts, tombstones, "id");
    appState.cyberStudyNotes = mergeSavedItemArray(appState.cyberStudyNotes, cloudNotes, tombstones, "id");

    await pushSavedItemsAndDeletes(userRef);
  }

  function mergeProfileWithLocalCustomizations(u, user) {
    if (!u || typeof appState === "undefined") return;
    const def = typeof defaultAppState !== "undefined" ? defaultAppState : {};
    const preferLocalField = (field, defaultVal) => {
      const cur = appState[field];
      const hasCustomLocal = cur != null && cur !== "" && cur !== defaultVal;
      if (hasCustomLocal) return;
      if (u[field] != null && u[field] !== "") appState[field] = u[field];
    };

    if (pendingRegistrationName) {
      appState.studentName = pendingRegistrationName;
    } else {
      preferLocalField("studentName", def.studentName || "Pbrain Developer");
    }
    if (u.userId && (!appState.userId || appState.userId === "PB-6BB7-24D5")) {
      appState.userId = u.userId;
    }
    preferLocalField("college", def.college || "");
    preferLocalField("degree", def.degree || "Computer Science & Engineering");
    preferLocalField("targetRole", def.targetRole || "Software & AI Engineer");
    preferLocalField("bio", def.bio);
    preferLocalField("learningGoal", def.learningGoal);
    preferLocalField("studentTrack", def.studentTrack);
    preferLocalField("defaultLang", def.defaultLang || "python");
    preferLocalField("themeMode", def.themeMode || "system");
    if (typeof u.cKannadaMode === "boolean" && !appState.cKannadaMode) {
      appState.cKannadaMode = u.cKannadaMode;
    }
    if (!appState.avatarDataUrl && u.avatarDataUrl) {
      const safeCloudAvatar = sanitizeAvatarUrl(u.avatarDataUrl);
      if (safeCloudAvatar) appState.avatarDataUrl = safeCloudAvatar;
    }
    if (u.accountSettings) {
      appState.accountSettings = { ...u.accountSettings, ...(appState.accountSettings || {}) };
    }
    if (u.privacySettings) {
      const pinKeep = {
        securityPinEnabled: !!(appState.privacySettings && appState.privacySettings.securityPinEnabled),
        securityPinHash: (appState.privacySettings && appState.privacySettings.securityPinHash) || ""
      };
      appState.privacySettings = { ...u.privacySettings, ...(appState.privacySettings || {}), ...pinKeep };
    }
    if (!appState.localMigratedAt && u.localMigratedAt) {
      appState.localMigratedAt = Number(u.localMigratedAt);
    }
    if (user && user.email) {
      appState.studentEmail = user.email;
    }
  }

  async function syncOnSignIn(user) {
    if (!user || typeof appState === "undefined") return;

    const prevUid = appState.firebaseUid || null;
    let unownedOfflinePayload = null;

    if (prevUid && prevUid !== user.uid) {
      saveUidLocalSnapshot(prevUid);
      resetActiveStateToCleanDefaults();
      loadUidLocalSnapshotIfPresent(user.uid);
    } else if (!prevUid) {
      if (hasMeaningfulLocalProgress(appState)) {
        createTimestampedPreMigrationBackup(user.uid);
        unownedOfflinePayload = JSON.parse(JSON.stringify(appState));
      }
      const restoredSnapshot = loadUidLocalSnapshotIfPresent(user.uid);
      if (restoredSnapshot && unownedOfflinePayload) {
        const snapReset = Number(appState.resetEpochMillis || 0);
        const offlineUpdated = Number(unownedOfflinePayload.localUpdatedAt || 0);
        if (!(snapReset > 0 && offlineUpdated > 0 && offlineUpdated < snapReset)) {
          mergeProgressObjects(appState, unownedOfflinePayload, false);
          appState.savedHtmlPages = mergeSavedItemArray(unownedOfflinePayload.savedHtmlPages, appState.savedHtmlPages, appState.deletedSavedItemIds, "id");
          appState.savedSandboxScripts = mergeSavedItemArray(unownedOfflinePayload.savedSandboxScripts, appState.savedSandboxScripts, appState.deletedSavedItemIds, "id");
          appState.cyberStudyNotes = mergeSavedItemArray(unownedOfflinePayload.cyberStudyNotes, appState.cyberStudyNotes, appState.deletedSavedItemIds, "id");
        }
      }
    }

    if (pendingRegistrationName && (!pendingRegistrationUid || pendingRegistrationUid === user.uid)) {
      appState.studentName = pendingRegistrationName;
    } else if (user.displayName && (!appState.studentName || appState.studentName === "Pbrain Developer")) {
      appState.studentName = user.displayName;
    }
    if (user.email) {
      appState.studentEmail = user.email;
    }
    if (!appState.userId || appState.userId === "PB-6BB7-24D5") {
      appState.userId = generateUniqueUserId();
    }

    appState.firebaseUid = user.uid;
    appState.isLoggedIn = true;
    appState.sessionAuthVersion = 3;
    appState.authMode = "firebase";
    restoreSafeAccountSnapshot(user.uid, user.email);

    if (!db) {
      if (!appState.localMigratedAt) appState.localMigratedAt = Date.now();
      saveUidLocalSnapshot(user.uid);
      if (typeof saveAppState === "function") saveAppState({ syncCloud: false });
      return;
    }

    resetSyncSignatures();
    lastSyncedUid = user.uid;

    try {
      const userRef = db.collection("users").doc(user.uid);
      const progRef = userRef.collection("progress").doc("state");
      const [userSnap, progSnap] = await Promise.all([userRef.get(), progRef.get()]);
      if (typeof PBrainApiMonitor !== "undefined" && PBrainApiMonitor.recordFirestoreRead) {
        PBrainApiMonitor.recordFirestoreRead(2, "signIn.profile+progress");
      }

      if (userSnap.exists) {
        const cloudProfile = userSnap.data() || {};
        lastSyncedProfileSig = stableContentSig(cloudProfile);
        mergeProfileWithLocalCustomizations(cloudProfile, user);
      }
      if (!appState.localMigratedAt) {
        appState.localMigratedAt = Date.now();
      }

      if (progSnap.exists) {
        const cloudProg = progSnap.data() || {};
        lastSyncedProgressSig = stableContentSig(cloudProg);
        mergeProgressObjects(appState, cloudProg, true);
      }

      await syncSavedItemsOnSignIn(userRef);
      await pushCloudProgress({ overwriteProgress: false, skipSavedItems: true });
    } catch (_) {
      pendingOfflineSync = true;
      if (!appState.localMigratedAt) appState.localMigratedAt = Date.now();
    }

    saveUidLocalSnapshot(user.uid);
    if (typeof saveAppState === "function") saveAppState({ syncCloud: false });
  }

  async function pushCloudProgress(options = {}) {
    if (!db || !currentUser || typeof appState === "undefined") return false;
    if (appState.firebaseUid && appState.firebaseUid !== currentUser.uid) return false;
    const uid = currentUser.uid;
    const userRef = db.collection("users").doc(uid);
    const progRef = userRef.collection("progress").doc("state");
    const safeEmail = (currentUser.email || appState.studentEmail || "student@pbrain.dev").slice(0, 160);
    const safeName = (appState.studentName || currentUser.displayName || "Pbrain Developer").slice(0, 80);

    if (!appState.localMigratedAt) {
      appState.localMigratedAt = Date.now();
    }

    const safePrivacy = appState.privacySettings ? {
      hideEmailInHeader: !!appState.privacySettings.hideEmailInHeader,
      privateActivityMode: !!appState.privacySettings.privateActivityMode,
      telemetryEnabled: appState.privacySettings.telemetryEnabled !== false
    } : { hideEmailInHeader: false, privateActivityMode: false, telemetryEnabled: true };

    const safeAccount = appState.accountSettings ? {
      autoSaveCodeHistory: appState.accountSettings.autoSaveCodeHistory !== false,
      dailyPracticeReminders: appState.accountSettings.dailyPracticeReminders !== false
    } : { autoSaveCodeHistory: true, dailyPracticeReminders: true };

    const profileDoc = {
      uid,
      userId: String(appState.userId || generateUniqueUserId()).slice(0, 32),
      studentName: safeName.length >= 2 ? safeName : "Pbrain Developer",
      studentEmail: safeEmail.length >= 3 ? safeEmail : "student@pbrain.dev",
      college: String(appState.college || "").slice(0, 160),
      degree: String(appState.degree || "").slice(0, 120),
      targetRole: String(appState.targetRole || "").slice(0, 120),
      bio: String(appState.bio || "").slice(0, 500),
      learningGoal: String(appState.learningGoal || "").slice(0, 300),
      studentTrack: String(appState.studentTrack || "").slice(0, 120),
      defaultLang: String(appState.defaultLang || "python").slice(0, 32),
      themeMode: ["system", "light", "dark"].includes(appState.themeMode) ? appState.themeMode : "system",
      darkMode: !!appState.darkMode,
      cKannadaMode: !!appState.cKannadaMode,
      avatarDataUrl: appState.avatarDataUrl || null,
      accountSettings: safeAccount,
      privacySettings: safePrivacy,
      localMigratedAt: Math.max(0, Math.round(Number(appState.localMigratedAt))),
      updatedAt: Date.now()
    };

    const progressDoc = buildProgressDocumentPayload();
    if (options.overwriteProgress) {
      progressDoc.resetEpochMillis = Date.now();
      appState.resetEpochMillis = progressDoc.resetEpochMillis;
    }

    if (isBrowserOffline()) {
      pendingOfflineSync = true;
      saveUidLocalSnapshot(uid);
      if (typeof PBrainApiMonitor !== "undefined" && PBrainApiMonitor.recordFirestoreSkipped) {
        PBrainApiMonitor.recordFirestoreSkipped("offline", 1);
      }
      return false;
    }

    if (lastSyncedUid !== uid) {
      resetSyncSignatures();
      lastSyncedUid = uid;
    }

    const force = !!options.force || !!options.overwriteProgress;
    const profileSig = stableContentSig(profileDoc);
    const progressSig = stableContentSig(progressDoc);
    const ops = [];
    let skippedCount = 0;

    if (force || profileSig !== lastSyncedProfileSig) {
      ops.push({ type: "set", ref: userRef, data: profileDoc, options: { merge: true } });
    } else {
      skippedCount++;
    }

    if (force || progressSig !== lastSyncedProgressSig) {
      ops.push({ type: "set", ref: progRef, data: progressDoc, options: { merge: !!options.overwriteProgress ? false : true } });
    } else {
      skippedCount++;
    }

    let savedMeta = null;
    if (!options.skipSavedItems) {
      savedMeta = collectChangedSavedItemOps(userRef, force);
      ops.push(...savedMeta.ops);
      skippedCount += savedMeta.skipped;
    }

    if (skippedCount > 0 && typeof PBrainApiMonitor !== "undefined" && PBrainApiMonitor.recordFirestoreSkipped) {
      PBrainApiMonitor.recordFirestoreSkipped("diff", skippedCount);
    }

    if (!ops.length) {
      pendingOfflineSync = false;
      return true;
    }

    try {
      const res = await commitWriteOps(ops);
      lastSyncedProfileSig = profileSig;
      lastSyncedProgressSig = progressSig;
      if (savedMeta) {
        lastSyncedSavedItemSigs = savedMeta.nextSigs;
        lastSyncedTombstones = savedMeta.nextTombstones;
      }
      pendingOfflineSync = false;
      if (typeof PBrainApiMonitor !== "undefined" && PBrainApiMonitor.recordFirestoreWrite) {
        PBrainApiMonitor.recordFirestoreWrite(res.committed, res.deletes, res.usedBatch, options.overwriteProgress ? "reset_sync" : "delta_sync");
      }
      saveUidLocalSnapshot(uid);
      return true;
    } catch (_) {
      pendingOfflineSync = true;
      saveUidLocalSnapshot(uid);
      return false;
    }
  }

  function scheduleCloudSync() {
    if (!currentUser || !db) return;
    if (syncTimer) clearTimeout(syncTimer);
    syncTimer = setTimeout(() => {
      syncTimer = null;
      pushCloudProgress().catch(() => {});
    }, SYNC_DEBOUNCE_MS);
  }

  async function syncResetState(options = {}) {
    if (syncTimer) { clearTimeout(syncTimer); syncTimer = null; }
    resetAllProgressFields({ clearSavedItems: !!options.clearSavedItems, stampResetEpoch: true });
    if (typeof saveAppState === "function") saveAppState();
    if (!currentUser || !db) return false;
    return pushCloudProgress({ overwriteProgress: true });
  }

  async function handleSessionExpired(reason) {
    if (authHandlingExpired) return;
    authHandlingExpired = true;
    try {
      if (syncTimer) { clearTimeout(syncTimer); syncTimer = null; }
      const msg = reason || "Your session expired. Please sign in again to continue.";
      sessionExpiredNotice = msg;
      lastAuthError = msg;
      if (typeof appState !== "undefined" && appState.firebaseUid) {
        saveUidLocalSnapshot(appState.firebaseUid);
      }
      currentUser = null;
      resetSyncSignatures();
      if (auth && typeof auth.signOut === "function") {
        await auth.signOut().catch(() => {});
      }
      resetActiveStateToCleanDefaults();
      if (typeof saveAppState === "function") saveAppState({ syncCloud: false });
      if (typeof window !== "undefined" && typeof window.onPBrainSessionExpired === "function") {
        window.onPBrainSessionExpired(msg);
      } else if (typeof window !== "undefined" && typeof window.onPBrainAuthChanged === "function") {
        window.onPBrainAuthChanged(null);
      }
    } finally {
      authHandlingExpired = false;
    }
  }

  function isGoogleProviderAvailable() {
    return !!(auth && typeof firebase !== "undefined" && firebase.auth && typeof firebase.auth.GoogleAuthProvider === "function");
  }

  function getAuthProviders(userObj = currentUser) {
    const u = userObj || currentUser;
    if (!u || !Array.isArray(u.providerData)) return [];
    return u.providerData.map(p => p && p.providerId ? String(p.providerId) : "").filter(Boolean);
  }

  function hasPasswordProvider(userObj = currentUser) {
    return getAuthProviders(userObj).includes("password");
  }

  function hasGoogleProvider(userObj = currentUser) {
    return getAuthProviders(userObj).includes("google.com");
  }

  function isEmailVerified(userObj = currentUser) {
    const u = userObj || currentUser;
    return !!(u && u.emailVerified === true);
  }

  function init() {
    if (readyPromise) return readyPromise;
    readyPromise = new Promise(resolve => {
      const cfg = typeof window !== "undefined" ? window.PBRAIN_FIREBASE_CONFIG : null;
      if (typeof firebase === "undefined" || !cfg || !cfg.apiKey || !cfg.projectId) {
        readyResolved = true;
        resolve(null);
        return;
      }
      app = firebase.apps && firebase.apps.length ? firebase.app() : firebase.initializeApp(cfg);
      auth = firebase.auth();
      if (typeof firebase.firestore === "function") {
        db = firebase.firestore();
      }

      if (typeof auth.getRedirectResult === "function") {
        auth.getRedirectResult().catch(err => {
          lastAuthError = formatAuthError(err);
          if (typeof window.onPBrainAuthError === "function") {
            window.onPBrainAuthError(lastAuthError, err);
          }
        });
      }

      const handleAuthState = async user => {
        if (registrationInProgress && user && !pendingRegistrationUid) {
          pendingRegistrationUid = user.uid;
        }
        currentUser = user || null;
        if (user) {
          sessionExpiredNotice = "";
          // Wait briefly if registerWithEmail is still finishing updateProfile so displayName never races
          if (registrationInProgress) {
            if (!readyResolved) {
              readyResolved = true;
              resolve(currentUser);
            }
            return;
          }
          await syncOnSignIn(user);
        } else if (typeof appState !== "undefined" && appState.firebaseUid) {
          if (syncTimer) { clearTimeout(syncTimer); syncTimer = null; }
          saveUidLocalSnapshot(appState.firebaseUid);
          resetActiveStateToCleanDefaults();
          if (typeof saveAppState === "function") saveAppState({ syncCloud: false });
        }
        if (!readyResolved) {
          readyResolved = true;
          resolve(currentUser);
        }
        if (typeof window.onPBrainAuthChanged === "function") {
          window.onPBrainAuthChanged(currentUser);
        }
      };

      auth.onAuthStateChanged(handleAuthState);

      if (typeof auth.onIdTokenChanged === "function") {
        auth.onIdTokenChanged(async user => {
          if (!user && currentUser) {
            if (voluntarySignOutInProgress) return;
            await handleSessionExpired("Your session expired. Please sign in again to continue.");
          } else if (user) {
            currentUser = user;
          }
        });
      }

      if (typeof document !== "undefined") {
        document.addEventListener("visibilitychange", () => {
          if (document.visibilityState === "hidden" && currentUser && db && (syncTimer || pendingOfflineSync)) {
            if (syncTimer) { clearTimeout(syncTimer); syncTimer = null; }
            pushCloudProgress().catch(() => {});
          }
        });
      }
      if (typeof window !== "undefined" && !onlineListenerBound) {
        onlineListenerBound = true;
        window.addEventListener("online", () => {
          if (currentUser && db && (pendingOfflineSync || syncTimer)) {
            if (syncTimer) { clearTimeout(syncTimer); syncTimer = null; }
            pushCloudProgress().catch(() => {});
          }
        });
      }
    });
    return readyPromise;
  }

  async function signInWithEmail(email, password) {
    if (!auth) throw new Error("Firebase Authentication is not configured.");
    const em = validateEmail(email);
    if (!em.ok) throw new Error(em.error);
    if (!password) throw new Error("Please enter your account password.");
    try {
      sessionExpiredNotice = "";
      const cred = await auth.signInWithEmailAndPassword(em.email, String(password));
      return cred.user;
    } catch (err) {
      throw new Error(formatAuthError(err));
    }
  }

  async function registerWithEmail(name, email, password) {
    if (!auth) throw new Error("Firebase Authentication is not configured.");
    if (registrationInProgress) {
      throw new Error("Account creation is already in progress. Please wait.");
    }
    const trimmedName = String(name || "").trim();
    if (trimmedName.length < 2 || trimmedName.length > 80) {
      throw new Error("Please enter your full name (2 to 80 characters).");
    }
    const em = validateEmail(email);
    if (!em.ok) throw new Error(em.error);
    const pwCheck = validatePassword(password, { minLength: MIN_PASSWORD_LENGTH });
    if (!pwCheck.ok) throw new Error(pwCheck.error);

    registrationInProgress = true;
    pendingRegistrationName = trimmedName;
    pendingRegistrationUid = null;
    try {
      sessionExpiredNotice = "";
      const cred = await auth.createUserWithEmailAndPassword(em.email, String(password));
      const user = cred && cred.user ? cred.user : null;
      if (user) {
        pendingRegistrationUid = user.uid;
        currentUser = user;
        if (typeof user.updateProfile === "function") {
          await user.updateProfile({ displayName: trimmedName }).catch(() => {});
        }
        if (typeof user.sendEmailVerification === "function") {
          await user.sendEmailVerification().catch(() => {});
        }
      }
      registrationInProgress = false;
      if (user) {
        await syncOnSignIn(user);
      }
      pendingRegistrationName = "";
      pendingRegistrationUid = null;
      if (typeof window !== "undefined" && typeof window.onPBrainAuthChanged === "function") {
        window.onPBrainAuthChanged(currentUser);
      }
      return user;
    } catch (err) {
      registrationInProgress = false;
      pendingRegistrationName = "";
      pendingRegistrationUid = null;
      throw new Error(formatAuthError(err));
    }
  }

  async function sendPasswordReset(email) {
    if (!auth) throw new Error("Firebase Authentication is not configured.");
    const em = validateEmail(email);
    if (!em.ok) throw new Error(em.error);
    try {
      await auth.sendPasswordResetEmail(em.email);
      return true;
    } catch (err) {
      throw new Error(formatAuthError(err));
    }
  }

  async function resendVerificationEmail() {
    if (!auth || !currentUser) throw new Error("Please sign in with your Firebase account first.");
    if (currentUser.emailVerified) {
      return { alreadyVerified: true, message: "Your email address is already verified." };
    }
    if (typeof currentUser.sendEmailVerification !== "function") {
      throw new Error("Email verification is not supported in this authentication build.");
    }
    try {
      await currentUser.sendEmailVerification();
      return { alreadyVerified: false, message: `Verification email sent to ${currentUser.email || "your inbox"}.` };
    } catch (err) {
      throw new Error(formatAuthError(err));
    }
  }

  async function reloadUser() {
    if (!auth || !currentUser) return null;
    try {
      if (typeof currentUser.reload === "function") {
        await currentUser.reload();
      }
      currentUser = auth.currentUser || currentUser;
      if (typeof currentUser.getIdToken === "function") {
        await currentUser.getIdToken(true);
      }
      return currentUser;
    } catch (err) {
      if (isTokenExpiredError(err)) {
        await handleSessionExpired(formatAuthError(err));
        return null;
      }
      throw new Error(formatAuthError(err));
    }
  }

  async function reauthenticateUser({ password, useGoogleReauth } = {}) {
    if (!auth || !currentUser) throw new Error("Please sign in again before performing this action.");
    if (typeof currentUser.reauthenticateWithCredential !== "function" && typeof currentUser.reauthenticateWithPopup !== "function") {
      throw new Error("Reauthentication is not supported in this environment.");
    }
    try {
      if (useGoogleReauth || (!hasPasswordProvider(currentUser) && hasGoogleProvider(currentUser))) {
        if (!isGoogleProviderAvailable()) throw new Error("Google reauthentication is unavailable.");
        const provider = new firebase.auth.GoogleAuthProvider();
        provider.setCustomParameters({ prompt: "select_account" });
        const reauthRes = await currentUser.reauthenticateWithPopup(provider);
        if (reauthRes && reauthRes.user) currentUser = reauthRes.user;
        return true;
      }
      if (!password) throw new Error("Please enter your current password to confirm.");
      if (!currentUser.email || typeof firebase === "undefined" || !firebase.auth || !firebase.auth.EmailAuthProvider) {
        throw new Error("Password reauthentication is unavailable for this account.");
      }
      const cred = firebase.auth.EmailAuthProvider.credential(currentUser.email, String(password));
      await currentUser.reauthenticateWithCredential(cred);
      return true;
    } catch (err) {
      if (err && err.code) throw new Error(formatAuthError(err));
      throw err instanceof Error ? err : new Error("Reauthentication failed.");
    }
  }

  async function changePassword(currentPassword, newPassword) {
    if (!auth || !currentUser) throw new Error("Please sign in with your Firebase account first.");
    if (!hasPasswordProvider(currentUser)) {
      throw new Error("Password changes are managed by your Google account provider.");
    }
    if (!currentPassword) throw new Error("Please enter your current password.");
    const pwCheck = validatePassword(newPassword, { minLength: RECOMMENDED_PASSWORD_LENGTH });
    if (!pwCheck.ok) throw new Error(pwCheck.error);
    if (String(currentPassword) === String(newPassword)) {
      throw new Error("New password must be different from your current password.");
    }
    await reauthenticateUser({ password: currentPassword });
    try {
      await currentUser.updatePassword(String(newPassword));
      return true;
    } catch (err) {
      throw new Error(formatAuthError(err));
    }
  }

  async function deleteUserFirestoreDocs(uid) {
    if (!db || !uid) return { deletedSaved: 0, deletedProfile: false, deletedProgress: false, warnings: [] };
    const warnings = [];
    let deletedSaved = 0;
    let deletedProfile = false;
    let deletedProgress = false;
    const userRef = db.collection("users").doc(uid);

    try {
      const savedSnap = await userRef.collection("savedItems").get();
      const deleteOps = [];
      savedSnap.forEach(doc => {
        deleteOps.push({ type: "delete", ref: doc.ref });
      });
      if (deleteOps.length) {
        await commitWriteOps(deleteOps);
        deletedSaved = deleteOps.length;
      }
    } catch (err) {
      warnings.push("Some saved items could not be removed from cloud storage.");
    }

    try {
      await userRef.collection("progress").doc("state").delete();
      deletedProgress = true;
    } catch (err) {
      warnings.push("Cloud progress document requires updated Firestore delete rules to be removed.");
    }

    try {
      await userRef.delete();
      deletedProfile = true;
    } catch (err) {
      warnings.push("Cloud profile document requires updated Firestore delete rules to be removed.");
    }

    return { deletedSaved, deletedProfile, deletedProgress, warnings };
  }

  async function deleteAccount({ password, useGoogleReauth } = {}) {
    if (!auth || !currentUser) throw new Error("Please sign in with your Firebase account first.");
    const uid = currentUser.uid;
    if (syncTimer) { clearTimeout(syncTimer); syncTimer = null; }

    // Step 1: Reauthenticate BEFORE deleting any cloud or local data.
    await reauthenticateUser({ password, useGoogleReauth });

    // Step 2: Remove Firestore user data first while auth token is still valid.
    const cleanup = await deleteUserFirestoreDocs(uid);

    // Step 3: Delete Firebase Authentication user record.
    voluntarySignOutInProgress = true;
    try {
      await currentUser.delete();
    } catch (err) {
      voluntarySignOutInProgress = false;
      throw new Error(formatAuthError(err));
    }

    // Step 4: Only after account deletion succeeds, wipe UID-isolated local data & reset state.
    currentUser = null;
    sessionExpiredNotice = "";
    voluntarySignOutInProgress = false;
    resetSyncSignatures();
    clearUidLocalData(uid);
    resetActiveStateToCleanDefaults();
    if (typeof saveAppState === "function") saveAppState({ syncCloud: false });
    if (typeof window !== "undefined" && typeof window.onPBrainAuthChanged === "function") {
      window.onPBrainAuthChanged(null);
    }
    return { ok: true, cleanup };
  }

  async function signInWithGoogle() {
    if (!auth) throw new Error("Firebase Authentication is not configured.");
    if (!isGoogleProviderAvailable()) throw new Error("Google Sign-In is not available in this build.");
    const provider = new firebase.auth.GoogleAuthProvider();
    provider.setCustomParameters({ prompt: "select_account" });
    try {
      sessionExpiredNotice = "";
      const cred = await auth.signInWithPopup(provider);
      return cred.user;
    } catch (err) {
      const code = err && err.code ? String(err.code) : "";
      if (!isEmbeddedIframe() && (code === "auth/popup-blocked" || code === "auth/operation-not-supported-in-this-environment")) {
        await auth.signInWithRedirect(provider);
        return null;
      }
      throw new Error(formatAuthError(err));
    }
  }

  async function signOut(options = {}) {
    if (syncTimer) { clearTimeout(syncTimer); syncTimer = null; }
    const exitingUid = currentUser ? currentUser.uid : (typeof appState !== "undefined" ? appState.firebaseUid : null);
    if (currentUser && db && !options.skipCloudPush) {
      await pushCloudProgress().catch(() => {});
    }
    if (exitingUid) {
      saveUidLocalSnapshot(exitingUid);
    }
    voluntarySignOutInProgress = true;
    try {
      if (auth) await auth.signOut().catch(() => {});
      currentUser = null;
      sessionExpiredNotice = "";
      registrationInProgress = false;
      pendingRegistrationName = "";
      pendingRegistrationUid = null;
      resetSyncSignatures();
      if (options.clearActiveState !== false) {
        resetActiveStateToCleanDefaults();
        if (typeof saveAppState === "function") saveAppState({ syncCloud: false });
      }
    } finally {
      voluntarySignOutInProgress = false;
    }
  }

  async function getIdToken(forceRefresh = false) {
    if (!currentUser) return "";
    try {
      return await currentUser.getIdToken(forceRefresh);
    } catch (err) {
      if (isTokenExpiredError(err)) {
        await handleSessionExpired(formatAuthError(err));
        return "";
      }
      throw err;
    }
  }

  return {
    init,
    signInWithEmail,
    registerWithEmail,
    sendPasswordReset,
    resendVerificationEmail,
    reloadUser,
    reauthenticateUser,
    changePassword,
    deleteAccount,
    signInWithGoogle,
    signOut,
    getIdToken,
    pushCloudProgress,
    scheduleCloudSync,
    syncResetState,
    markSavedItemDeleted,
    resetAllProgressFields,
    clearUidLocalData,
    listPreMigrationBackups,
    restorePreMigrationBackup,
    restoreSafeAccountSnapshot,
    saveSafeAccountSnapshot,
    generateUniqueUserId,
    validateEmail,
    validatePassword,
    evaluatePasswordStrength,
    formatAuthError,
    getAuthProviders,
    hasPasswordProvider,
    hasGoogleProvider,
    isEmailVerified,
    isGoogleProviderAvailable,
    getCurrentUser: () => currentUser,
    getLastAuthError: () => lastAuthError,
    getSessionExpiredNotice: () => sessionExpiredNotice,
    clearSessionExpiredNotice: () => { sessionExpiredNotice = ""; },
    isEmbeddedIframe,
    isConfigured: () => !!auth
  };
})();
