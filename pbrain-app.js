// PBrain Complete Web Companion — State, Adaptive Navigation, DSA 37 Runner,
// Real Code Runner (13 Languages), 5 Java Graph Labs, 1,670-Item Search & SHA-256 Backup

const STORAGE_KEY = "pbrain_web_state_v2";
const defaultAppState = {
  currentPage: "login",
  historyStack: [],
  darkMode: false,
  themeMode: "system",
  defaultLang: "python",
  isLoggedIn: false,
  authMode: null,
  sessionAuthVersion: 2,
  firebaseUid: null,
  localMigratedAt: null,
  resetEpochMillis: 0,
  localUpdatedAt: 0,
  deletedSavedItemIds: {},
  userId: "PB-6BB7-24D5",
  studentName: "Pbrain Developer",
  studentEmail: "student@pbrain.dev",
  college: "",
  degree: "Computer Science & Engineering",
  targetRole: "Software & AI Engineer",
  bio: "Building problem-solving fluency across algorithms, systems, and data science.",
  learningGoal: "Learn, practice, and build rock-solid programming logic",
  avatarDataUrl: null,
  studentTrack: "Computer Science & Full-Stack Learner",
  completedTrackIds: [],
  completedLessonIds: [],
  lastOpenedLessonByTrack: {},
  bookmarkedTrackIds: [],
  completedMilestones: [],
  solvedDsaNumbers: [],
  completedDsaTopicIds: [],
  completedDsaNotesQuestionIds: [],
  bookmarkedDsaNotesQuestionIds: [],
  completedDsaNotesTopicIds: [],
  ranAlgoIds: [],
  completedMissions: [],
  completedCyberTopicIds: [],
  completedCyberToolIds: [],
  completedCyberLinuxIds: [],
  completedCyberNetworkIds: [],
  completedCyberCryptoIds: [],
  reviewedCyberQaIds: [],
  cyberStudyNotes: [],
  cyberBestQuizPct: 0,
  savedHtmlPages: [],
  savedSandboxScripts: [],
  exploredJavaFrameworkIds: [],
  solvedPracticeIds: [],
  completedCampusTopicIds: [],
  cKannadaMode: false,
  quizScore: 0,
  quizHistory: [],
  quizScoresByKey: {},
  aiChats: [],
  activities: []
};

let appState = loadAppState();

function loadAppState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      const merged = { ...defaultAppState, ...parsed, historyStack: [] };
      const ver = Number(parsed.sessionAuthVersion || 0);
      // Never trust persisted localStorage login flags as proof of Firebase auth on boot.
      // Firebase sessions (ver >= 3) stay signed out until PBrainAuth.init() verifies a live user.
      // Offline Local Workspace (ver === 2) is restored only when explicitly marked authMode === "local" without a Firebase UID.
      if (ver >= 3) {
        merged.isLoggedIn = false;
        merged.authMode = null;
        merged.sessionAuthVersion = ver;
      } else if (ver === 2 && parsed.isLoggedIn === true && parsed.authMode === "local" && !parsed.firebaseUid) {
        merged.isLoggedIn = true;
        merged.authMode = "local";
        merged.sessionAuthVersion = 2;
      } else {
        merged.isLoggedIn = false;
        merged.authMode = null;
        merged.sessionAuthVersion = 2;
      }
      return merged;
    }
  } catch (_) {}
  const fresh = { ...defaultAppState };
  if (typeof PBrainAuth !== "undefined" && PBrainAuth.generateUniqueUserId) {
    fresh.userId = PBrainAuth.generateUniqueUserId();
  }
  return fresh;
}

function saveAppState(options = {}) {
  try {
    appState.localUpdatedAt = Date.now();
    localStorage.setItem(STORAGE_KEY, JSON.stringify({ ...appState, historyStack: [] }));
  } catch (_) {}
  const syncCloud = !options || options.syncCloud !== false;
  if (syncCloud && typeof PBrainAuth !== "undefined" && PBrainAuth.scheduleCloudSync && PBrainAuth.getCurrentUser && PBrainAuth.getCurrentUser()) {
    PBrainAuth.scheduleCloudSync();
  }
}

function recordActivity(text, structuredMeta) {
  appState.activities = [{ text, time: new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" }) }, ...appState.activities].slice(0, 20);
  if (typeof PBrainProfile !== "undefined" && PBrainProfile.ensureStateShape) {
    PBrainProfile.ensureStateShape();
  }
  if (appState.telemetry && (!appState.privacySettings || appState.privacySettings.telemetryEnabled !== false)) {
    const d = new Date();
    const today = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
    if (Array.isArray(appState.telemetry.activeDatesIso) && !appState.telemetry.activeDatesIso.includes(today)) {
      appState.telemetry.activeDatesIso.push(today);
    }
    if (structuredMeta && (!appState.accountSettings || appState.accountSettings.autoSaveCodeHistory !== false) && (!appState.privacySettings || !appState.privacySettings.privateActivityMode)) {
      appState.telemetry.recentActivity = [{
        id: structuredMeta.id || `act_${Date.now()}`,
        title: structuredMeta.title || text,
        languageId: structuredMeta.languageId || "core",
        languageLabel: structuredMeta.languageLabel || "PBrain",
        status: structuredMeta.status || "COMPLETED",
        durationSeconds: null,
        detail: structuredMeta.detail || "",
        timestampMillis: Date.now()
      }, ...(appState.telemetry.recentActivity || [])].slice(0, 25);
    }
  }
  saveAppState();
  renderProgressAndProfile();
  renderHomeStats();
}

function escapeHtml(str) {
  return String(str == null ? "" : str)
    .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
}

// ============================================================================
// Adaptive Navigation Across All 16 PBrain Screens
// ============================================================================
const AUTH_PAGES = new Set(["login", "signup", "forgot-password"]);

const PAGE_META = {
  "login": { title: "Sign In", sub: "Welcome back to PBrain", tab: "login" },
  "signup": { title: "Create Account", sub: "Join PBrain Workspace", tab: "login" },
  "forgot-password": { title: "Reset Password", sub: "Recover your PBrain account", tab: "login" },
  "home": { title: "PBrain", sub: "Learn • Code • Practice • Grow", tab: "home" },
  "learn": { title: "Learn & Curriculum", sub: "Basic • Intermediate • Advanced", tab: "learn" },
  "practice": { title: "Practice Zone", sub: "14-Course Dedicated Practice • Find the Bug • Guess the Output", tab: "practice" },
  "bug-hunter": { title: "Bug Hunter", sub: "4 Levels • Find & Fix the Bug • Live Test Grading (+20 XP)", tab: "practice" },
  "output-master": { title: "Output Master", sub: "4 Levels • 8 Topics • Predict First, Then Run (+15 XP)", tab: "practice" },
  "dsa": { title: "DSA Course Hub", sub: "15 Visual Topics • 37 DSA Practice Problems • 13 Notes & 5 Graph Labs", tab: "learn" },
  "compiler": { title: "Code Runner", sub: "14 Languages (Live Sandbox + Judge0 CE / SQLite / Wandbox)", tab: "practice" },
  "java-algorithms": { title: "Java Algorithms Visual Lab", sub: "Bellman-Ford, Topological, Kruskal, Prim & Dijkstra", tab: "practice" },
  "ai-studio": { title: "Pbrain AI Studio", sub: "Server-Backed Gemini Mentor • Code Reviewer & Grounding", tab: "practice" },
  "ai-chat": { title: "PBrain AI Chat", sub: "Gemini Tutor • English & Kannada • Multi-Thread History", tab: "practice" },
  "quiz-zone": { title: "PBrain Quiz Zone", sub: "12 Categories • 2,156 Verified MCQs", tab: "practice" },
  "three-d-lab": { title: "3D Learning Lab", sub: "6 Interactive WebGL Three.js Scenes (EN / ಕನ್ನಡ)", tab: "learn" },
  "cyber-security": { title: "Complete Cyber Security", sub: "16 Topics • 20 Python Labs • SHA-256 & Zero Trust", tab: "learn" },
  "linux-terminal": { title: "Linux CLI Simulator", sub: "15 Modules • Interactive Bash Sandbox • 24 Missions & 70 Command Guides", tab: "practice" },
  "interview-prep": { title: "Campus Interview Prep", sub: "25 Categories • 1,250 Verified MCQs, Guides & Coding", tab: "learn" },
  "mind-fresh": { title: "Mind Fresh Zone", sub: "15 Categories (1,530+ Qs), Memory Grid & Dev Memes", tab: "practice" },
  "roadmap": { title: "Career Learning Roadmaps", sub: "Full Stack, AI Engineer, Systems & Data Science", tab: "learn" },
  "progress": { title: "Your Progress", sub: "Mastery, Analytics, Badges & Coding History", tab: "progress" },
  "profile": { title: "Developer Profile", sub: "Achievements, Appearance & SHA-256 Backup", tab: "profile" }
};

function isFirebaseConfigured() {
  return typeof PBrainAuth !== "undefined" && !!(PBrainAuth.isConfigured && PBrainAuth.isConfigured());
}

function isFirebaseAuthenticated() {
  return isFirebaseConfigured() && !!(PBrainAuth.getCurrentUser && PBrainAuth.getCurrentUser());
}

function isLocalWorkspaceMode() {
  return !isFirebaseConfigured() && !!(appState && appState.isLoggedIn === true && appState.authMode === "local" && !appState.firebaseUid);
}

function isSessionAuthenticated() {
  if (isFirebaseConfigured()) {
    return isFirebaseAuthenticated();
  }
  return isLocalWorkspaceMode();
}

function isAuthPage(pageId) {
  return AUTH_PAGES.has(pageId);
}

function validateAuthEmail(emailRaw) {
  if (typeof PBrainAuth !== "undefined" && PBrainAuth.validateEmail) {
    return PBrainAuth.validateEmail(emailRaw);
  }
  const email = String(emailRaw || "").trim();
  if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email)) {
    return { ok: false, error: "Please enter a valid email address (for example, name@example.com)." };
  }
  return { ok: true, email };
}

function setAuthAlertBox(id, msg) {
  const box = document.getElementById(id);
  if (!box) return;
  if (!msg) {
    box.style.display = "none";
    box.textContent = "";
    return;
  }
  box.textContent = String(msg);
  box.style.display = "block";
}

function showLoginError(msg) {
  if (msg) setAuthAlertBox("loginSuccessBox", "");
  setAuthAlertBox("loginErrorBox", msg);
}

function showLoginSuccess(msg) {
  if (msg) setAuthAlertBox("loginErrorBox", "");
  setAuthAlertBox("loginSuccessBox", msg);
}

function showSignupError(msg) {
  if (msg) setAuthAlertBox("signupSuccessBox", "");
  setAuthAlertBox("signupErrorBox", msg);
}

function showSignupSuccess(msg) {
  if (msg) setAuthAlertBox("signupErrorBox", "");
  setAuthAlertBox("signupSuccessBox", msg);
}

function showForgotError(msg) {
  if (msg) setAuthAlertBox("forgotSuccessBox", "");
  setAuthAlertBox("forgotErrorBox", msg);
}

function showForgotSuccess(msg) {
  if (msg) setAuthAlertBox("forgotErrorBox", "");
  setAuthAlertBox("forgotSuccessBox", msg);
}

function showSessionExpiredBanner(msg) {
  setAuthAlertBox("loginSessionExpiredBox", msg || "");
}

function setAuthButtonLoading(btn, isLoading, loadingLabel, defaultLabel) {
  if (!btn) return;
  btn.disabled = !!isLoading;
  btn.classList.toggle("is-loading", !!isLoading);
  btn.setAttribute("aria-busy", String(!!isLoading));
  const labelEl = btn.querySelector ? btn.querySelector(".btn-label") : null;
  if (labelEl) {
    if (isLoading && loadingLabel) labelEl.textContent = loadingLabel;
    else if (!isLoading && defaultLabel) labelEl.textContent = defaultLabel;
  } else if (isLoading && loadingLabel) {
    btn.textContent = loadingLabel;
  } else if (!isLoading && defaultLabel) {
    btn.textContent = defaultLabel;
  }
}

function updatePasswordStrengthUI(inputEl, barId, textId) {
  const bar = document.getElementById(barId);
  const label = document.getElementById(textId);
  const val = inputEl ? String(inputEl.value || "") : "";
  if (!bar && !label) return;
  if (!val) {
    if (bar) {
      bar.style.width = "0%";
      bar.className = "pw-strength-bar";
    }
    if (label) label.textContent = "";
    return;
  }
  const info = (typeof PBrainAuth !== "undefined" && PBrainAuth.evaluatePasswordStrength)
    ? PBrainAuth.evaluatePasswordStrength(val)
    : { score: val.length >= 10 ? 4 : val.length >= 8 ? 3 : val.length >= 6 ? 2 : 1, label: val.length >= 10 ? "Strong" : val.length >= 8 ? "Good" : val.length >= 6 ? "Fair" : "Weak" };
  const pct = Math.max(15, Math.min(100, (Number(info.score) || 1) * 25));
  const cls = String(info.label || "weak").toLowerCase().replace(/[^a-z]/g, "") || "weak";
  if (bar) {
    bar.style.width = `${pct}%`;
    bar.className = `pw-strength-bar ${cls}`;
  }
  if (label) {
    label.textContent = `Password strength: ${info.label}`;
  }
}

function resetPasswordVisibilityForIds(ids) {
  ids.forEach(id => {
    const inp = document.getElementById(id);
    if (inp) inp.type = "password";
    const btn = document.querySelector(`[data-toggle-pw="${id}"]`);
    if (btn) {
      btn.textContent = "Show";
      btn.setAttribute("aria-pressed", "false");
      btn.setAttribute("aria-label", "Show password");
    }
  });
}

function renderAuthScreens() {
  const fbConfigured = isFirebaseConfigured();
  const googleAvailable = fbConfigured && typeof PBrainAuth !== "undefined" && PBrainAuth.isGoogleProviderAvailable
    ? !!PBrainAuth.isGoogleProviderAvailable()
    : fbConfigured;
  const embedded = typeof PBrainAuth !== "undefined" && PBrainAuth.isEmbeddedIframe && PBrainAuth.isEmbeddedIframe();

  // Session expired banner (if triggered)
  const expiredNotice = (typeof PBrainAuth !== "undefined" && PBrainAuth.getSessionExpiredNotice)
    ? PBrainAuth.getSessionExpiredNotice()
    : "";
  if (expiredNotice) showSessionExpiredBanner(expiredNotice);

  // Embedded iframe hints
  const loginHint = document.getElementById("loginIframeHint");
  const signupHint = document.getElementById("signupIframeHint");
  if (loginHint) loginHint.style.display = (googleAvailable && embedded) ? "block" : "none";
  if (signupHint) signupHint.style.display = (googleAvailable && embedded) ? "block" : "none";

  // Google Sign-In buttons + dividers
  const loginGoogleBtn = document.getElementById("loginGoogleBtn");
  const loginOrDivider = document.getElementById("loginOrDivider");
  const signupGoogleBtn = document.getElementById("signupGoogleBtn");
  const signupOrDivider = document.getElementById("signupOrDivider");
  if (loginGoogleBtn) loginGoogleBtn.style.display = googleAvailable ? "inline-flex" : "none";
  if (loginOrDivider) loginOrDivider.style.display = googleAvailable ? "flex" : "none";
  if (signupGoogleBtn) signupGoogleBtn.style.display = googleAvailable ? "inline-flex" : "none";
  if (signupOrDivider) signupOrDivider.style.display = googleAvailable ? "flex" : "none";

  // Local offline workspace button (strictly hidden when Firebase is configured)
  const guestBtn = document.getElementById("loginGuestBtn");
  if (guestBtn) guestBtn.style.display = fbConfigured ? "none" : "inline-flex";

  // Notices & disabled state when Firebase Auth is not configured
  const loginNotice = document.getElementById("loginBackendNotice");
  const signupNotice = document.getElementById("signupBackendNotice");
  const forgotNotice = document.getElementById("forgotBackendNotice");

  const loginSubmitBtn = document.getElementById("loginSubmitBtn");
  const signupSubmitBtn = document.getElementById("signupSubmitBtn");
  const forgotSubmitBtn = document.getElementById("forgotSubmitBtn");
  const loginEmailInp = document.getElementById("loginEmailInput");
  const loginPassInp = document.getElementById("loginPasswordInput");
  const signupNameInp = document.getElementById("signupNameInput");
  const signupEmailInp = document.getElementById("signupEmailInput");
  const signupPassInp = document.getElementById("signupPasswordInput");
  const signupConfirmInp = document.getElementById("signupConfirmPasswordInput");
  const forgotEmailInp = document.getElementById("forgotEmailInput");

  if (fbConfigured) {
    if (loginNotice) {
      loginNotice.innerHTML = `<strong>Firebase Authentication Active:</strong> Sign in with your verified email &amp; password${googleAvailable ? " or Google" : ""}. Your courses, code, and profile stay isolated to your private account.`;
    }
    if (signupNotice) {
      signupNotice.innerHTML = `<strong>Create a Verified Account:</strong> Register with your email and a strong password. PBrain sends an automatic verification link after sign-up.`;
    }
    if (forgotNotice) {
      forgotNotice.innerHTML = `<strong>Firebase Password Recovery:</strong> Enter your registered email address to receive a password reset link.`;
    }
    if (loginSubmitBtn) loginSubmitBtn.disabled = false;
    if (signupSubmitBtn) signupSubmitBtn.disabled = false;
    if (forgotSubmitBtn) forgotSubmitBtn.disabled = false;
    [loginEmailInp, loginPassInp, signupNameInp, signupEmailInp, signupPassInp, signupConfirmInp, forgotEmailInp].forEach(el => {
      if (el) el.disabled = false;
    });
  } else {
    if (loginNotice) {
      loginNotice.innerHTML = `<strong>Firebase Auth Not Configured:</strong> Live account sign-in requires valid Firebase credentials in <code>pbrain-config.js</code>. Simulated logins are disabled. Use <strong>Continue in Local Workspace (Offline)</strong> below to learn on this device.`;
    }
    if (signupNotice) {
      signupNotice.innerHTML = `<strong>Firebase Auth Required:</strong> Account registration is disabled until Firebase Authentication is configured in <code>pbrain-config.js</code>. You can still use the offline Local Workspace from the Sign In screen.`;
    }
    if (forgotNotice) {
      forgotNotice.innerHTML = `<strong>Firebase Auth Required:</strong> Password reset emails cannot be sent until Firebase Authentication is configured in <code>pbrain-config.js</code>.`;
    }
    if (loginSubmitBtn) loginSubmitBtn.disabled = true;
    if (signupSubmitBtn) signupSubmitBtn.disabled = true;
    if (forgotSubmitBtn) forgotSubmitBtn.disabled = true;
    [loginEmailInp, loginPassInp, signupNameInp, signupEmailInp, signupPassInp, signupConfirmInp, forgotEmailInp].forEach(el => {
      if (el) el.disabled = true;
    });
  }

  if (typeof PBrainProfile !== "undefined" && PBrainProfile.renderThemeSelectors) {
    PBrainProfile.renderThemeSelectors();
  }
  if (typeof PBrainProfile !== "undefined" && PBrainProfile.render) {
    PBrainProfile.render();
  }
}

function renderLoginScreen() {
  renderAuthScreens();
}

function enterLocalWorkspace() {
  showLoginError("");
  showLoginSuccess("");
  if (isFirebaseConfigured()) {
    showLoginError("Offline Local Workspace is disabled when Firebase Authentication is active. Please sign in with your account.");
    return false;
  }
  appState.isLoggedIn = true;
  appState.authMode = "local";
  appState.firebaseUid = null;
  appState.sessionAuthVersion = 2;
  appState.historyStack = [];
  saveAppState({ syncCloud: false });
  if (typeof recordActivity === "function") {
    recordActivity(`Entered Local Workspace (${appState.studentName || "Developer"})`);
  }
  completeAuthNavigationToHome();
  return true;
}

async function submitLoginForm() {
  showLoginError("");
  showLoginSuccess("");
  showSessionExpiredBanner("");
  if (typeof PBrainAuth !== "undefined" && PBrainAuth.clearSessionExpiredNotice) {
    PBrainAuth.clearSessionExpiredNotice();
  }

  if (!isFirebaseConfigured()) {
    showLoginError("Firebase Authentication is not configured in pbrain-config.js. Use Continue in Local Workspace (Offline) for device-only study.");
    return false;
  }

  const emailInp = document.getElementById("loginEmailInput");
  const passInp = document.getElementById("loginPasswordInput");
  const submitBtn = document.getElementById("loginSubmitBtn");
  const googleBtn = document.getElementById("loginGoogleBtn");

  const emailCheck = validateAuthEmail(emailInp ? emailInp.value : "");
  if (!emailCheck.ok) {
    showLoginError(emailCheck.error);
    if (emailInp && emailInp.focus) emailInp.focus();
    return false;
  }
  const password = passInp ? passInp.value : "";
  if (!password) {
    showLoginError("Please enter your account password.");
    if (passInp && passInp.focus) passInp.focus();
    return false;
  }

  setAuthButtonLoading(submitBtn, true, "Signing In...", "Sign In");
  if (googleBtn) googleBtn.disabled = true;

  try {
    const user = await PBrainAuth.signInWithEmail(emailCheck.email, password);
    if (passInp) passInp.value = "";
    resetPasswordVisibilityForIds(["loginPasswordInput"]);
    if (user && isAuthPage(appState.currentPage)) {
      completeAuthNavigationToHome();
    }
    return true;
  } catch (err) {
    showLoginError(err && err.message ? err.message : "Unable to sign in. Please check your credentials and connection.");
    return false;
  } finally {
    setAuthButtonLoading(submitBtn, false, "Signing In...", "Sign In");
    if (googleBtn) googleBtn.disabled = false;
  }
}

async function submitSignupForm() {
  showSignupError("");
  showSignupSuccess("");

  if (!isFirebaseConfigured()) {
    showSignupError("Firebase Authentication is not configured in pbrain-config.js. Account creation requires live Firebase Auth.");
    return false;
  }

  const nameInp = document.getElementById("signupNameInput");
  const emailInp = document.getElementById("signupEmailInput");
  const passInp = document.getElementById("signupPasswordInput");
  const confirmInp = document.getElementById("signupConfirmPasswordInput");
  const submitBtn = document.getElementById("signupSubmitBtn");
  const googleBtn = document.getElementById("signupGoogleBtn");

  const name = String(nameInp ? nameInp.value : "").replace(/[\u0000-\u001F\u007F]/g, "").trim();
  if (name.length < 2 || name.length > 80) {
    showSignupError("Please enter your full name (2 to 80 characters).");
    if (nameInp && nameInp.focus) nameInp.focus();
    return false;
  }
  const emailCheck = validateAuthEmail(emailInp ? emailInp.value : "");
  if (!emailCheck.ok) {
    showSignupError(emailCheck.error);
    if (emailInp && emailInp.focus) emailInp.focus();
    return false;
  }
  const password = passInp ? passInp.value : "";
  const confirmPassword = confirmInp ? confirmInp.value : "";
  if (typeof PBrainAuth !== "undefined" && PBrainAuth.validatePassword) {
    const pwCheck = PBrainAuth.validatePassword(password, { minLength: 6 });
    if (!pwCheck.ok) {
      showSignupError(pwCheck.error);
      if (passInp && passInp.focus) passInp.focus();
      return false;
    }
  } else if (!password || password.length < 6) {
    showSignupError("Password must be at least 6 characters long.");
    if (passInp && passInp.focus) passInp.focus();
    return false;
  }
  if (password !== confirmPassword) {
    showSignupError("Passwords do not match. Please re-enter the same password.");
    if (confirmInp && confirmInp.focus) confirmInp.focus();
    return false;
  }

  setAuthButtonLoading(submitBtn, true, "Creating Account...", "Create Account");
  if (googleBtn) googleBtn.disabled = true;

  try {
    const user = await PBrainAuth.registerWithEmail(name, emailCheck.email, password);
    if (passInp) passInp.value = "";
    if (confirmInp) confirmInp.value = "";
    resetPasswordVisibilityForIds(["signupPasswordInput", "signupConfirmPasswordInput"]);
    updatePasswordStrengthUI(null, "signupStrengthBar", "signupStrengthText");
    showSignupSuccess("Account created! A verification email has been sent if supported by your Firebase project.");
    if (user && isAuthPage(appState.currentPage)) {
      completeAuthNavigationToHome();
    }
    return true;
  } catch (err) {
    showSignupError(err && err.message ? err.message : "Could not create account. Please try again.");
    return false;
  } finally {
    setAuthButtonLoading(submitBtn, false, "Creating Account...", "Create Account");
    if (googleBtn) googleBtn.disabled = false;
  }
}

async function submitForgotPasswordForm() {
  showForgotError("");
  showForgotSuccess("");

  if (!isFirebaseConfigured()) {
    showForgotError("Firebase Authentication is not configured in pbrain-config.js. Password reset emails cannot be sent yet.");
    return false;
  }

  const emailInp = document.getElementById("forgotEmailInput");
  const submitBtn = document.getElementById("forgotSubmitBtn");
  const emailCheck = validateAuthEmail(emailInp ? emailInp.value : "");
  if (!emailCheck.ok) {
    showForgotError(emailCheck.error);
    if (emailInp && emailInp.focus) emailInp.focus();
    return false;
  }

  setAuthButtonLoading(submitBtn, true, "Sending Link...", "Send Reset Link");
  try {
    await PBrainAuth.sendPasswordReset(emailCheck.email);
    showForgotSuccess(`If an account exists for ${emailCheck.email}, a password reset link has been sent. Check your inbox and spam folder, then return to Sign In.`);
    return true;
  } catch (err) {
    showForgotError(err && err.message ? err.message : "Unable to send password reset email right now.");
    return false;
  } finally {
    setAuthButtonLoading(submitBtn, false, "Sending Link...", "Send Reset Link");
  }
}

async function handleGoogleAuth(errorFn, googleBtnId, submitBtnId) {
  if (typeof errorFn === "function") errorFn("");
  showLoginSuccess("");
  showSignupSuccess("");
  if (!isFirebaseConfigured()) {
    if (typeof errorFn === "function") errorFn("Firebase Authentication is not configured yet in pbrain-config.js.");
    return false;
  }
  const googleBtn = document.getElementById(googleBtnId);
  const submitBtn = document.getElementById(submitBtnId);
  if (googleBtn) googleBtn.disabled = true;
  if (submitBtn) submitBtn.disabled = true;
  try {
    const user = await PBrainAuth.signInWithGoogle();
    resetPasswordVisibilityForIds(["loginPasswordInput", "signupPasswordInput", "signupConfirmPasswordInput"]);
    const passInp = document.getElementById("loginPasswordInput");
    if (passInp) passInp.value = "";
    if (user && isAuthPage(appState.currentPage)) {
      completeAuthNavigationToHome();
    }
    return true;
  } catch (err) {
    if (typeof errorFn === "function") errorFn(err && err.message ? err.message : "Google Sign-In could not be completed.");
    return false;
  } finally {
    if (googleBtn) googleBtn.disabled = false;
    if (submitBtn) submitBtn.disabled = false;
  }
}

function handleGoogleLogin() {
  return handleGoogleAuth(showLoginError, "loginGoogleBtn", "loginSubmitBtn");
}

let isRestoringRoute = false;
let dsaRestoreSeq = 0;
let pendingSharedHash = "";
const PENDING_SHARED_HASH_KEY = "pbrain_pending_shared_hash";

function isRestorableSharedHash(rawHash) {
  const clean = String(rawHash || "").replace(/^#\/?/, "").trim();
  if (!clean) return false;
  const base = clean.split("?")[0].split("/")[0].toLowerCase();
  if (!base || isAuthPage(base) || base === "home") return false;
  return true;
}

function savePendingSharedHash(rawHash) {
  if (!isRestorableSharedHash(rawHash)) return;
  const normalized = String(rawHash).startsWith("#") ? String(rawHash) : `#${rawHash}`;
  pendingSharedHash = normalized;
  try {
    if (typeof sessionStorage !== "undefined") sessionStorage.setItem(PENDING_SHARED_HASH_KEY, normalized);
  } catch (_) {}
}

function consumePendingSharedHash() {
  let hash = pendingSharedHash || "";
  pendingSharedHash = "";
  try {
    if (typeof sessionStorage !== "undefined") {
      if (!hash) hash = sessionStorage.getItem(PENDING_SHARED_HASH_KEY) || "";
      sessionStorage.removeItem(PENDING_SHARED_HASH_KEY);
    }
  } catch (_) {}
  return isRestorableSharedHash(hash) ? hash : "";
}

function resolveCourseRouteTrackId(rawId) {
  const raw = String(rawId || "").trim();
  if (!raw) return "";
  if (typeof PBrainDataLoader !== "undefined" && typeof PBrainDataLoader.resolveCourseId === "function") {
    const resolved = PBrainDataLoader.resolveCourseId(raw);
    if (resolved) return resolved;
  }
  if (typeof TRACKS !== "undefined" && Array.isArray(TRACKS)) {
    const low = raw.toLowerCase();
    const match = TRACKS.find(t =>
      String(t.id || "").toLowerCase() === low ||
      String(t.dataFile || "").toLowerCase() === low
    );
    if (match) return match.id;
  }
  return raw;
}

function buildUrlHash() {
  const p = appState.currentPage || "home";
  if (p === "learn") {
    const ch = typeof PBrainCourseHub !== "undefined" && PBrainCourseHub.getState ? PBrainCourseHub.getState() : null;
    if (ch && ch.trackId) {
      if (ch.activeSubTab === "lessons" && ch.topicViewOpen && ch.lessonKey) {
        return `#course/${encodeURIComponent(ch.trackId)}/lesson/${encodeURIComponent(ch.lessonKey)}`;
      }
      if (ch.activeSubTab === "programs" && ch.cProgramViewOpen && ch.cProgramSelectedId) {
        return `#course/${encodeURIComponent(ch.trackId)}/program/${encodeURIComponent(ch.cProgramSelectedId)}`;
      }
      if (ch.activeSubTab === "practice" && ch.rPracticeViewOpen && ch.rPracticeSelectedId) {
        return `#course/${encodeURIComponent(ch.trackId)}/practice/${encodeURIComponent(ch.rPracticeSelectedId)}`;
      }
      const base = `#course/${encodeURIComponent(ch.trackId)}/${encodeURIComponent(ch.activeSubTab || "home")}`;
      if (ch.activeSubTab === "lessons" && ch.moduleId) {
        return `${base}?module=${encodeURIComponent(ch.moduleId)}`;
      }
      return base;
    }
    return "#learn";
  }
  if (p === "dsa") {
    const dv = typeof PBrainDsaViz !== "undefined" && PBrainDsaViz.getState ? PBrainDsaViz.getState() : null;
    const tab = (dv && dv.activeDsaTab) || "home";
    if (tab === "lessons" && dv && dv.lessonViewMode === "lesson" && dv.activeLessonId) return `#dsa/lessons/${encodeURIComponent(dv.activeLessonId)}`;
    if (tab === "visualizers" && dv && dv.visualizerViewMode === "topic" && dv.activeTopicId) return `#dsa/visualizers/${encodeURIComponent(dv.activeTopicId)}`;
    if (tab === "notes" && dv && dv.activeNoteTopicId) return `#dsa/notes/${encodeURIComponent(dv.activeNoteTopicId)}`;
    if (tab === "practice" && dsaPracticeViewMode === "detail" && selectedDsaNum) return `#dsa/practice/${encodeURIComponent(String(selectedDsaNum))}`;
    return `#dsa/${encodeURIComponent(tab)}`;
  }
  if (p === "practice") {
    const pr = typeof PBrainPractice !== "undefined" && PBrainPractice.getState ? PBrainPractice.getState() : null;
    if (pr && pr.activeCourseId) {
      const segs = ["practice", encodeURIComponent(pr.activeCourseId), encodeURIComponent(pr.mode || "coding_problems")];
      if (pr.activeProblemId) segs.push(encodeURIComponent(pr.activeProblemId));
      return `#${segs.join("/")}`;
    }
    return "#practice";
  }
  if (p === "cyber-security") {
    const cy = typeof CyberModule !== "undefined" && CyberModule.getState ? CyberModule.getState() : null;
    if (cy && cy.activeTab === "info" && cy.activeInfoTopicNumber !== null && cy.activeInfoTopicNumber !== undefined) {
      return `#cyber-security/topic/${encodeURIComponent(String(cy.activeInfoTopicNumber))}`;
    }
    if (cy && cy.activeTab) return `#cyber-security/${encodeURIComponent(cy.activeTab)}`;
    return "#cyber-security";
  }
  if (p === "three-d-lab") {
    const td = typeof PBrain3D !== "undefined" && PBrain3D.getState ? PBrain3D.getState() : null;
    if (td && td.activeSceneId) return `#three-d-lab/${encodeURIComponent(td.activeSceneId)}`;
    return "#three-d-lab";
  }
  if (p === "interview-prep") {
    const iv = typeof InterviewModule !== "undefined" && InterviewModule.getState ? InterviewModule.getState() : null;
    if (iv && iv.tab === "mcq" && iv.activeMcqCategory) {
      return `#interview-prep/mcq/${encodeURIComponent(iv.activeMcqCategory)}`;
    }
    if (iv && iv.tab === "mcq" && iv.selectedGroup && iv.selectedGroup !== "all") {
      return `#interview-prep/group/${encodeURIComponent(iv.selectedGroup)}`;
    }
    if (iv && iv.selectedItemKey) return `#interview-prep/faq_guides/${encodeURIComponent(iv.selectedItemKey)}`;
    if (iv && iv.tab && iv.tab !== "mcq") return `#interview-prep/${encodeURIComponent(iv.tab)}`;
    return "#interview-prep";
  }
  if (p === "roadmap") {
    const rm = typeof CareerRoadmapModule !== "undefined" && CareerRoadmapModule.getState ? CareerRoadmapModule.getState() : null;
    if (rm && rm.activePathId) return `#roadmap/${encodeURIComponent(rm.activePathId)}`;
    return "#roadmap";
  }
  if (p === "quiz-zone") {
    const qz = typeof QuizZoneModule !== "undefined" && QuizZoneModule.getState ? QuizZoneModule.getState() : null;
    if (qz && qz.stage && qz.stage !== "dashboard") return `#quiz-zone/${encodeURIComponent(qz.selectedSubject || "all")}`;
    return "#quiz-zone";
  }
  if (p === "compiler") {
    return `#compiler/${encodeURIComponent(compilerLang || "java")}`;
  }
  if (p === "mind-fresh") {
    const mf = typeof PBrainMindFresh !== "undefined" && PBrainMindFresh.getState ? PBrainMindFresh.getState() : null;
    if (mf && mf.activeTab && mf.activeTab !== "categories") {
      if (mf.activeTab === "challenge" && mf.selectedCatId) {
        return `#mind-fresh/category/${encodeURIComponent(mf.selectedCatId)}`;
      }
      return `#mind-fresh/${encodeURIComponent(mf.activeTab)}`;
    }
    return "#mind-fresh";
  }
  return `#${p}`;
}

const EXIT_CONFIRM_WINDOW_MS = 2200;
let lastRootBackAt = 0;
let backToastTimer = null;
let sentinelInstalled = false;
let exitingAtRoot = false;

function getOpenModals() {
  if (typeof document === "undefined" || !document.querySelectorAll) return [];
  return Array.from(document.querySelectorAll(".modal-backdrop.open"));
}

function closeTopmostModal() {
  const open = getOpenModals();
  if (!open.length) return false;
  const top = open[open.length - 1];
  const id = top && top.id ? String(top.id) : "";
  if (id === "plotViewerModal" && typeof PBrainVisuals !== "undefined" && PBrainVisuals.closePlotModal) {
    PBrainVisuals.closePlotModal();
    return true;
  }
  if (id === "htmlFullscreenModal" && typeof PBrainCourseHub !== "undefined" && PBrainCourseHub.closeHtmlFullscreen) {
    PBrainCourseHub.closeHtmlFullscreen();
    return true;
  }
  if (top && top.classList) top.classList.remove("open");
  return true;
}

function showBackExitToast(message) {
  if (typeof document === "undefined" || !document.body) return;
  let toast = document.getElementById("pbrainBackExitToast");
  if (!toast) {
    toast = document.createElement("div");
    toast.id = "pbrainBackExitToast";
    toast.setAttribute("role", "status");
    toast.setAttribute("aria-live", "polite");
    toast.style.cssText = [
      "position:fixed",
      "left:50%",
      "bottom:84px",
      "transform:translateX(-50%)",
      "z-index:9999",
      "padding:10px 18px",
      "border-radius:999px",
      "font-size:0.84rem",
      "font-weight:700",
      "background:var(--text-primary,#0f172a)",
      "color:var(--bg-surface,#ffffff)",
      "box-shadow:0 10px 28px rgba(15,23,42,0.28)",
      "pointer-events:none",
      "opacity:0",
      "transition:opacity 0.18s ease"
    ].join(";");
    document.body.appendChild(toast);
  }
  toast.textContent = String(message || "Press Back again to exit PBrain");
  toast.style.opacity = "1";
  if (backToastTimer) clearTimeout(backToastTimer);
  backToastTimer = setTimeout(() => {
    if (toast) toast.style.opacity = "0";
  }, EXIT_CONFIRM_WINDOW_MS);
}

function hideBackExitToast() {
  if (backToastTimer) {
    clearTimeout(backToastTimer);
    backToastTimer = null;
  }
  if (typeof document === "undefined") return;
  const toast = document.getElementById("pbrainBackExitToast");
  if (toast) toast.style.opacity = "0";
}

function getHistoryDepth() {
  if (typeof history === "undefined" || !history.state) return 0;
  if (history.state.pbrainSentinel === true) return 0;
  if (typeof history.state.depth === "number" && Number.isFinite(history.state.depth)) {
    return Math.max(0, history.state.depth);
  }
  return history.state.pbrainNav === true ? 1 : 0;
}

function syncUrlHash(pushHistory = false) {
  if (isRestoringRoute) return;
  const nextHash = buildUrlHash();
  try {
    if (typeof location === "undefined" || typeof history === "undefined") return;
    const curState = history.state || {};
    const curDepth = getHistoryDepth();
    const isSameHash = location.hash === nextHash;
    const isSameState = curState.pbrainNav === true && curState.hash === nextHash && curState.pbrainSentinel !== true;

    if (curState.pbrainSentinel === true) {
      // Never overwrite the Home sentinel entry via replaceState.
      if (pushHistory && !isSameHash) {
        history.pushState({
          pbrainNav: true,
          pbrainSentinel: false,
          hash: nextHash,
          pageId: appState.currentPage || "home",
          depth: 1,
          prevHash: curState.hash || "#home"
        }, "", nextHash);
      }
      return;
    }

    if (pushHistory && !isSameHash) {
      history.pushState({
        pbrainNav: true,
        pbrainSentinel: false,
        hash: nextHash,
        pageId: appState.currentPage || "home",
        depth: Math.max(1, curDepth) + 1,
        prevHash: curState.hash || location.hash || "#home"
      }, "", nextHash);
    } else if (!isSameHash || !isSameState) {
      history.replaceState({
        pbrainNav: true,
        pbrainSentinel: false,
        hash: nextHash,
        pageId: appState.currentPage || "home",
        depth: Math.max(1, curDepth),
        prevHash: curState.prevHash || null
      }, "", nextHash);
    }
  } catch (_) {}
}

function syncUrlHashBackOrReplace() {
  if (isRestoringRoute) return;
  const targetHash = buildUrlHash();
  try {
    if (typeof history !== "undefined" && history.state && history.state.pbrainNav === true && !history.state.pbrainSentinel) {
      const depth = getHistoryDepth();
      if (depth > 1 && history.state.prevHash === targetHash) {
        history.back();
        return;
      }
    }
  } catch (_) {}
  syncUrlHash(false);
}

function installHomeSentinelIfNeeded(targetPageId = "home", targetHashOverride = null) {
  try {
    if (typeof history === "undefined" || typeof location === "undefined") return;
    exitingAtRoot = false;
    const pageId = PAGE_META[targetPageId] && !isAuthPage(targetPageId) ? targetPageId : "home";
    const targetHash = targetHashOverride || (pageId === "home" ? "#home" : `#${pageId}`);
    const sentinelState = { pbrainNav: true, pbrainSentinel: true, hash: "#home", pageId: "home", depth: 0, prevHash: null };
    const activeState = { pbrainNav: true, pbrainSentinel: false, hash: targetHash, pageId, depth: 1, prevHash: "#home" };
    if (!sentinelInstalled) {
      history.replaceState(sentinelState, "", targetHash);
      history.pushState(activeState, "", targetHash);
      sentinelInstalled = true;
    } else if (location.hash !== targetHash || !(history.state && history.state.pbrainNav)) {
      const curDepth = getHistoryDepth();
      history.pushState({
        ...activeState,
        depth: Math.max(1, curDepth) + 1,
        prevHash: (history.state && history.state.hash) || location.hash || "#home"
      }, "", targetHash);
    }
  } catch (_) {}
}

function completeAuthNavigationToHome() {
  lastRootBackAt = 0;
  exitingAtRoot = false;
  hideBackExitToast();
  sentinelInstalled = false;
  appState.historyStack = [];
  const pendingHash = consumePendingSharedHash();
  if (pendingHash) {
    restoreFromUrlHash(pendingHash, false);
    installHomeSentinelIfNeeded(appState.currentPage || "home", buildUrlHash());
    return;
  }
  navigateTo("home", false, { resetScroll: true });
  installHomeSentinelIfNeeded("home", "#home");
}

function tryUnwindNestedSubScreen() {
  if (appState.currentPage === "learn" && typeof PBrainCourseHub !== "undefined" && PBrainCourseHub.getState) {
    const ch = PBrainCourseHub.getState();
    if (ch && ch.trackId) {
      if (ch.activeSubTab === "lessons" && ch.topicViewOpen && PBrainCourseHub.backToTopics) {
        PBrainCourseHub.backToTopics();
        return true;
      }
      if (ch.activeSubTab === "programs" && ch.cProgramViewOpen && PBrainCourseHub.backToCPrograms) {
        PBrainCourseHub.backToCPrograms();
        return true;
      }
      if (ch.activeSubTab === "practice" && ch.rPracticeViewOpen && PBrainCourseHub.backToRPractice) {
        PBrainCourseHub.backToRPractice();
        return true;
      }
      activeTrackId = null;
      if (PBrainCourseHub.close) PBrainCourseHub.close(false);
      renderLearnPage();
      syncUrlHash(false);
      return true;
    }
  }
  if (appState.currentPage === "dsa" && typeof PBrainDsaViz !== "undefined" && PBrainDsaViz.getState) {
    const dv = PBrainDsaViz.getState();
    if (dv && dv.activeDsaTab === "lessons" && dv.lessonViewMode === "lesson" && PBrainDsaViz.backToLessonDirectory) {
      PBrainDsaViz.backToLessonDirectory();
      return true;
    }
    if (dv && dv.activeDsaTab === "visualizers" && dv.visualizerViewMode === "topic" && PBrainDsaViz.backToTopicDirectory) {
      PBrainDsaViz.backToTopicDirectory();
      return true;
    }
    if (dv && dv.activeDsaTab === "practice" && dsaPracticeViewMode === "detail") {
      backToDsaPracticeDirectory();
      return true;
    }
    if (dv && ["lessons", "visualizers", "notes", "practice"].includes(dv.activeDsaTab)) {
      PBrainDsaViz.setTab("home");
      return true;
    }
  }
  if (appState.currentPage === "practice" && typeof PBrainPractice !== "undefined" && PBrainPractice.getState) {
    const pr = PBrainPractice.getState();
    if (pr && pr.activeProblemId && PBrainPractice.selectCourse) {
      PBrainPractice.selectCourse(pr.activeCourseId || "all", { mode: pr.mode || "coding_problems", problemId: null });
      syncUrlHash(false);
      return true;
    }
  }
  if (appState.currentPage === "cyber-security" && typeof CyberModule !== "undefined" && CyberModule.getState) {
    const cy = CyberModule.getState();
    if (cy && cy.activeTab === "info" && cy.activeInfoTopicNumber !== null && cy.activeInfoTopicNumber !== undefined && CyberModule.closeInfoTopic) {
      CyberModule.closeInfoTopic();
      return true;
    }
    if (cy && cy.activeTab && cy.activeTab !== "info") {
      CyberModule.setTab("info");
      return true;
    }
  }
  if (appState.currentPage === "interview-prep" && typeof InterviewModule !== "undefined" && InterviewModule.getState) {
    const iv = InterviewModule.getState();
    if (iv && (iv.selectedItemKey || iv.inMcqSession) && InterviewModule.closeItem) {
      InterviewModule.closeItem();
      return true;
    }
  }
  if (appState.currentPage === "mind-fresh" && typeof PBrainMindFresh !== "undefined" && PBrainMindFresh.getState) {
    const mf = PBrainMindFresh.getState();
    if (mf && mf.activeTab && mf.activeTab !== "categories" && PBrainMindFresh.openHub) {
      PBrainMindFresh.openHub(true);
      return true;
    }
  }
  if (appState.currentPage === "quiz-zone" && typeof QuizZoneModule !== "undefined" && QuizZoneModule.getState) {
    const qz = QuizZoneModule.getState();
    if (qz && (qz.stage === "active" || qz.stage === "result") && QuizZoneModule.backToHub) {
      QuizZoneModule.backToHub();
      return true;
    }
    if (qz && qz.stage === "category" && QuizZoneModule.backToDashboard) {
      QuizZoneModule.backToDashboard();
      return true;
    }
  }
  return false;
}

function handleInAppBack() {
  lastRootBackAt = 0;
  exitingAtRoot = false;
  hideBackExitToast();
  // 1. Always close topmost open modal/drawer first.
  if (closeTopmostModal()) return true;

  // 2. Unified model: delegate to browser history when we have in-app depth > 1
  // so in-app Back and browser Back follow the exact same popstate transition path.
  try {
    if (typeof history !== "undefined" && history.state && history.state.pbrainNav === true && !history.state.pbrainSentinel && getHistoryDepth() > 1) {
      history.back();
      return true;
    }
  } catch (_) {}

  // 3. Fallback when sitting at depth <= 1 (e.g. direct deep-link boot).
  if (tryUnwindNestedSubScreen()) return true;

  let prev = null;
  while (Array.isArray(appState.historyStack) && appState.historyStack.length) {
    const candidate = appState.historyStack.pop();
    if (candidate && !isAuthPage(candidate) && candidate !== appState.currentPage && PAGE_META[candidate]) {
      prev = candidate;
      break;
    }
  }
  const target = prev || (isSessionAuthenticated() ? "home" : "login");
  if (target === appState.currentPage && target === "home") {
    return false;
  }
  navigateTo(target, false, { restoreScroll: true });
  return true;
}

function handlePopState(event) {
  if (isRestoringRoute) return;
  if (exitingAtRoot) {
    exitingAtRoot = false;
    return;
  }

  // 1. Always close open modals/drawers before leaving the current screen.
  if (closeTopmostModal()) {
    lastRootBackAt = 0;
    hideBackExitToast();
    try {
      const keepHash = buildUrlHash();
      if (typeof history !== "undefined") {
        const nextDepth = Math.max(1, getHistoryDepth() + 1);
        history.pushState({
          pbrainNav: true,
          pbrainSentinel: false,
          hash: keepHash,
          pageId: appState.currentPage || "home",
          depth: nextDepth,
          prevHash: (history.state && history.state.hash) || keepHash
        }, "", keepHash);
      }
    } catch (_) {}
    return;
  }

  // 2. Keep unauthenticated users on dedicated auth pages (#login, #signup, #forgot-password).
  if (!isSessionAuthenticated()) {
    const rawHash = typeof location !== "undefined" ? String(location.hash || "").replace(/^#\/?/, "").trim() : "";
    const targetAuth = isAuthPage(rawHash) ? rawHash : "login";
    navigateTo(targetAuth, false);
    return;
  }

  const state = (event && event.state) || (typeof history !== "undefined" ? history.state : null);

  // 3. Sentinel guard: prevent accidental exit when Back reaches the root entry.
  if (state && state.pbrainSentinel === true) {
    if (tryUnwindNestedSubScreen()) {
      syncUrlHash(true);
      return;
    }
    if (appState.currentPage && appState.currentPage !== "home") {
      navigateTo("home", false, { restoreScroll: true });
      try {
        history.pushState({
          pbrainNav: true,
          pbrainSentinel: false,
          hash: "#home",
          pageId: "home",
          depth: 1,
          prevHash: "#home"
        }, "", "#home");
      } catch (_) {}
      return;
    }
    const now = Date.now();
    if (now - lastRootBackAt > EXIT_CONFIRM_WINDOW_MS) {
      lastRootBackAt = now;
      try {
        history.pushState({
          pbrainNav: true,
          pbrainSentinel: false,
          hash: "#home",
          pageId: "home",
          depth: 1,
          prevHash: "#home"
        }, "", "#home");
      } catch (_) {}
      showBackExitToast("Press Back again to exit PBrain");
      return;
    }
    // Second Back press within confirmation window: step past sentinel to exit cleanly.
    lastRootBackAt = 0;
    hideBackExitToast();
    exitingAtRoot = true;
    try {
      if (typeof history !== "undefined") history.back();
    } catch (_) {
      exitingAtRoot = false;
    }
    return;
  }

  lastRootBackAt = 0;
  hideBackExitToast();
  const targetHash = typeof location !== "undefined" ? location.hash : "";
  restoreFromUrlHash(targetHash, false);
}

if (typeof window !== "undefined") {
  window.syncPBrainUrlHash = () => syncUrlHash(false);
  window.syncPBrainUrlHashPush = () => syncUrlHash(true);
  window.syncPBrainUrlHashBackOrReplace = () => syncUrlHashBackOrReplace();
  window.PBrainNav = {
    handlePopState,
    handleInAppBack,
    closeTopmostModal,
    getOpenModals,
    installHomeSentinelIfNeeded,
    tryUnwindNestedSubScreen,
    getHistoryDepth,
    syncUrlHashBackOrReplace,
    getDebugState: () => ({
      currentPage: appState.currentPage,
      historyStack: Array.isArray(appState.historyStack) ? [...appState.historyStack] : [],
      sentinelInstalled,
      historyDepth: getHistoryDepth(),
      lastRootBackAt,
      exitingAtRoot,
      openModalCount: getOpenModals().length
    })
  };
}

const TOP_LEVEL_TABS = new Set(["home", "learn", "practice", "progress", "profile"]);
const MAX_HISTORY_STACK = 30;
const pageScrollPositions = {};

function deduplicateHistoryStack(stack, activePage) {
  const out = [];
  for (const item of Array.isArray(stack) ? stack : []) {
    if (!item || isAuthPage(item) || !PAGE_META[item] || item === activePage) continue;
    const existing = out.indexOf(item);
    if (existing >= 0) {
      out.length = existing;
    }
    out.push(item);
  }
  return out.slice(-MAX_HISTORY_STACK);
}

function syncCourseFullscreenState(pageId) {
  const activePage = pageId || (typeof appState !== "undefined" ? appState.currentPage : "");
  const learnPage = typeof document !== "undefined" ? document.getElementById("page-learn") : null;
  const isCourseHubOpen = !!(activePage === "learn" && learnPage && learnPage.classList.contains("course-hub-active"));
  const isCyberOpen = activePage === "cyber-security";
  const isFullscreenCourse = activePage === "dsa" || isCyberOpen || isCourseHubOpen;
  if (typeof document !== "undefined" && document.body) {
    document.body.classList.toggle("course-fullscreen", isFullscreenCourse);
    const bodyStyle = document.body.style;
    if (isCyberOpen) {
      const cyberVars = {
        "--course-accent": "#0F766E",
        "--course-accent-dark": "#115E59",
        "--course-accent-deep": "#134E4A",
        "--course-accent-rgb": "15, 118, 110",
        "--course-accent-soft": "rgba(15, 118, 110, 0.10)",
        "--course-accent-soft-2": "rgba(15, 118, 110, 0.16)",
        "--course-accent-border": "rgba(15, 118, 110, 0.28)",
        "--course-accent-glow": "rgba(15, 118, 110, 0.24)",
        "--course-accent-dark-text": "#5EEAD4",
        "--course-hero-bg": "#134E4A",
        "--course-hero-bg-end": "#0F766E",
        "--course-bar-grad": "linear-gradient(90deg, #115E59, #0F766E)",
        "--course-pill-bg": "linear-gradient(135deg, #0F766E 0%, #115E59 100%)"
      };
      if (bodyStyle && typeof bodyStyle.setProperty === "function") {
        Object.entries(cyberVars).forEach(([k, v]) => bodyStyle.setProperty(k, v));
      }
      document.body.setAttribute("data-course-theme", "cyber");
      document.body.classList.add("course-themed");
    } else if (!isCourseHubOpen) {
      if (bodyStyle && typeof bodyStyle.removeProperty === "function") {
        ["--course-accent", "--course-accent-dark", "--course-accent-deep", "--course-accent-rgb",
         "--course-accent-soft", "--course-accent-soft-2", "--course-accent-border",
         "--course-accent-glow", "--course-accent-dark-text", "--course-hero-bg",
         "--course-hero-bg-end", "--course-bar-grad", "--course-pill-bg"].forEach(k => bodyStyle.removeProperty(k));
      }
      document.body.removeAttribute("data-course-theme");
      document.body.classList.remove("course-themed");
    }
  }
  return isFullscreenCourse;
}

if (typeof window !== "undefined") {
  window.syncPBrainCourseFullscreen = syncCourseFullscreenState;
}

function navigateTo(pageId, pushHistory = true, options = {}) {
  if (!isSessionAuthenticated() && !isAuthPage(pageId)) {
    pageId = "login";
    pushHistory = false;
  } else if (isSessionAuthenticated() && isAuthPage(pageId)) {
    pageId = "home";
  }
  if (!PAGE_META[pageId]) pageId = isSessionAuthenticated() ? "home" : "login";

  const viewport = document.getElementById("mainViewport");
  const prevPage = appState.currentPage;
  if (viewport && prevPage && !isAuthPage(prevPage) && prevPage !== pageId) {
    pageScrollPositions[prevPage] = Math.max(0, Number(viewport.scrollTop) || 0);
  }

  if (isAuthPage(pageId)) {
    appState.historyStack = [];
    if (pushHistory && prevPage !== pageId && isAuthPage(prevPage)) {
      // Allow browser Back from #signup / #forgot-password back to #login cleanly.
    }
  } else if (pushHistory && prevPage !== pageId && prevPage && !isAuthPage(prevPage)) {
    const cleaned = deduplicateHistoryStack(appState.historyStack, null);
    const existingIdx = cleaned.indexOf(pageId);
    if (existingIdx >= 0) {
      // Navigating to an already-visited page unwinds back to it instead of creating a loop
      appState.historyStack = cleaned.slice(0, existingIdx);
    } else {
      if (cleaned[cleaned.length - 1] !== prevPage) cleaned.push(prevPage);
      appState.historyStack = deduplicateHistoryStack(cleaned, pageId);
    }
  } else {
    appState.historyStack = deduplicateHistoryStack(appState.historyStack, pageId);
  }

  if (prevPage === "quiz-zone" && pageId !== "quiz-zone" && typeof QuizZoneModule !== "undefined" && QuizZoneModule.stopTimer) {
    QuizZoneModule.stopTimer();
  }
  if (prevPage === "mind-fresh" && pageId !== "mind-fresh" && typeof PBrainMindFresh !== "undefined" && PBrainMindFresh.stopChallengeTimer) {
    PBrainMindFresh.stopChallengeTimer();
  }
  appState.currentPage = pageId;
  // Local save preserves currentPage without triggering a Firestore write on every navigation.
  saveAppState({ syncCloud: false });
  syncUrlHash(pushHistory);

  if (typeof document !== "undefined" && document.body) {
    document.body.classList.toggle("auth-locked", isAuthPage(pageId));
  }
  syncCourseFullscreenState(pageId);

  document.querySelectorAll(".page").forEach(el => el.classList.remove("active"));
  const target = document.getElementById(`page-${pageId}`);
  if (target) target.classList.add("active");

  const meta = PAGE_META[pageId];
  const titleEl = document.getElementById("topBarTitle");
  const subEl = document.getElementById("topBarSubtitle");
  const topBarEl = document.getElementById("appTopBar");
  if (titleEl) titleEl.textContent = meta.title;
  if (subEl) subEl.textContent = meta.sub;
  if (topBarEl) topBarEl.classList.toggle("visible-bar", pageId !== "home" && !isAuthPage(pageId));
  const learnCompBtn = document.getElementById("learnHeaderCompilerBtn");
  if (learnCompBtn) learnCompBtn.style.display = pageId === "learn" ? "inline-flex" : "none";
  document.querySelectorAll(".non-learn-action").forEach(el => {
    el.style.display = pageId === "learn" ? "none" : "";
  });

  document.querySelectorAll(".nav-btn, .rail-btn").forEach(btn => {
    btn.classList.toggle("active", btn.dataset.tab === meta.tab);
  });

  if (viewport) {
    const shouldRestore = options.restoreScroll === true ||
      (!pushHistory && options.resetScroll !== true) ||
      (TOP_LEVEL_TABS.has(pageId) && options.resetScroll !== true);
    viewport.scrollTop = shouldRestore ? (Number(pageScrollPositions[pageId]) || 0) : 0;
  }

  if (isAuthPage(pageId)) renderAuthScreens();
  if (pageId === "home") renderHomePage();
  if (pageId === "learn") renderLearnPage();
  if (pageId === "practice") renderPracticePage();
  if (pageId === "bug-hunter" && typeof BugHunterModule !== "undefined") BugHunterModule.render();
  if (pageId === "output-master" && typeof OutputMasterModule !== "undefined") OutputMasterModule.render();
  if (pageId === "dsa" && typeof PBrainDsaViz !== "undefined") {
    if (options.preserveDsaTab !== true && typeof PBrainDsaViz.openCourseHome === "function") {
      PBrainDsaViz.openCourseHome();
    } else if (PBrainDsaViz.initHub) {
      PBrainDsaViz.initHub();
    }
  }
  if (pageId === "progress" || pageId === "profile") renderProgressAndProfile();
  if (pageId === "ai-studio") AiStudioModule.render();
  if (pageId === "ai-chat" && typeof PBrainAiChat !== "undefined" && PBrainAiChat.onShow) PBrainAiChat.onShow();
  if (pageId === "quiz-zone") QuizZoneModule.render();
  if (pageId === "three-d-lab") PBrain3D.init();
  if (pageId === "cyber-security") {
    if (options.preserveCyberTab !== true && typeof CyberModule !== "undefined" && CyberModule.setTab) {
      CyberModule.setTab("info");
    } else if (typeof CyberModule !== "undefined" && CyberModule.render) {
      CyberModule.render();
    }
  }
  if (pageId === "linux-terminal") PBrainLinux.render();
  if (pageId === "interview-prep") InterviewModule.render();
  if (pageId === "mind-fresh") PBrainMindFresh.render();
  if (pageId === "roadmap") CareerRoadmapModule.render();
  syncCourseFullscreenState(pageId);
}

function switchBottomTab(tabId) {
  const tab = TOP_LEVEL_TABS.has(tabId) ? tabId : "home";
  const viewport = document.getElementById("mainViewport");
  lastRootBackAt = 0;
  if (appState.currentPage === tab) {
    if (tab === "learn" && activeTrackId) {
      activeTrackId = null;
      if (typeof PBrainCourseHub !== "undefined" && PBrainCourseHub.close) PBrainCourseHub.close(true);
      renderLearnPage();
      syncUrlHash(false);
    }
    pageScrollPositions[tab] = 0;
    if (viewport) viewport.scrollTop = 0;
    return;
  }
  if (viewport && appState.currentPage && !isAuthPage(appState.currentPage)) {
    pageScrollPositions[appState.currentPage] = Math.max(0, Number(viewport.scrollTop) || 0);
  }
  if (tab !== "learn" && activeTrackId) {
    activeTrackId = null;
    if (typeof PBrainCourseHub !== "undefined" && PBrainCourseHub.close) PBrainCourseHub.close(true);
  }
  // Push browser history on tab switches so Back returns to the previous tab instead of exiting PBrain.
  navigateTo(tab, true, { restoreScroll: true });
}

if (typeof window !== "undefined") {
  window.switchPBrainTab = switchBottomTab;
  window.getPBrainScrollPositions = () => ({ ...pageScrollPositions });
}

function restoreFromUrlHash(rawHash, pushHistory = false) {
  const fullClean = String(rawHash || "").replace(/^#\/?/, "").trim();
  const qIdx = fullClean.indexOf("?");
  const pathClean = (qIdx >= 0 ? fullClean.slice(0, qIdx) : fullClean).replace(/\/+$/, "");
  const queryStr = qIdx >= 0 ? fullClean.slice(qIdx + 1) : "";
  const queryParams = new URLSearchParams(queryStr);
  if (!isSessionAuthenticated()) {
    if (isRestorableSharedHash(fullClean)) {
      savePendingSharedHash(`#${fullClean}`);
    }
    const targetAuth = isAuthPage(pathClean) ? pathClean : "login";
    navigateTo(targetAuth, false);
    return;
  }
  if (!pathClean || isAuthPage(pathClean)) {
    const fallback = (PAGE_META[appState.currentPage] && !isAuthPage(appState.currentPage)) ? appState.currentPage : "home";
    navigateTo(fallback, pushHistory);
    return;
  }
  const parts = pathClean.split("/").filter(Boolean).map(s => {
    try { return decodeURIComponent(s); } catch (_) { return s; }
  });
  const head = String(parts[0] || "").toLowerCase();

  isRestoringRoute = true;
  let deferFinalSync = false;
  try {
    if (head === "course" && parts[1]) {
      const rawTrackId = parts[1];
      const trackId = resolveCourseRouteTrackId(rawTrackId);
      const rawTab = String(parts[2] || "home").toLowerCase();
      const subId = parts[3] || null;
      const tab = rawTab === "lesson" ? "lessons" : (rawTab === "program" ? "programs" : rawTab);
      const openTopicDirectly = rawTab === "lesson" || (tab === "lessons" && !!subId);
      const openProgramDirectly = rawTab === "program" && !!subId;
      const openRPracticeDirectly = tab === "practice" && !!subId;
      const modParam = String(queryParams.get("module") || "").replace(/\/+$/, "").trim();
      const lvlParam = String(queryParams.get("level") || "").replace(/\/+$/, "").trim();
      const qParam = queryParams.get("q") || null;
      activeTrackId = trackId;
      navigateTo("learn", pushHistory);
      if (typeof PBrainCourseHub !== "undefined") {
        const curCh = PBrainCourseHub.getState ? PBrainCourseHub.getState() : null;
        if (curCh && curCh.trackId === trackId) {
          if (openTopicDirectly && PBrainCourseHub.selectLessonById) {
            PBrainCourseHub.selectLessonById(subId);
          } else if (tab === "lessons" && modParam && (PBrainCourseHub.openModuleLessonsById || PBrainCourseHub.openModuleLessons)) {
            if (PBrainCourseHub.openModuleLessonsById) PBrainCourseHub.openModuleLessonsById(modParam);
            else PBrainCourseHub.openModuleLessons(modParam);
          } else if (tab === "lessons" && !subId && curCh.activeSubTab === "lessons" && curCh.topicViewOpen && PBrainCourseHub.backToTopics) {
            PBrainCourseHub.backToTopics();
          } else if (openProgramDirectly && PBrainCourseHub.openCProgramById) {
            PBrainCourseHub.openCProgramById(subId);
          } else if (tab === "programs" && !subId && curCh.activeSubTab === "programs" && curCh.cProgramViewOpen && PBrainCourseHub.backToCPrograms) {
            PBrainCourseHub.backToCPrograms();
          } else if (openRPracticeDirectly && PBrainCourseHub.openRPracticeById) {
            PBrainCourseHub.openRPracticeById(subId);
          } else if (tab === "practice" && !subId && curCh.activeSubTab === "practice" && curCh.rPracticeViewOpen && PBrainCourseHub.backToRPractice) {
            PBrainCourseHub.backToRPractice();
          } else if (PBrainCourseHub.setTab) {
            PBrainCourseHub.setTab(tab);
          }
        } else if (PBrainCourseHub.open) {
          deferFinalSync = true;
          const explicitTab = openProgramDirectly ? "program" : (openRPracticeDirectly ? "practice_detail" : tab);
          const openOpts = (modParam || lvlParam) ? { moduleFilter: modParam, levelFilter: lvlParam } : undefined;
          PBrainCourseHub.open(trackId, subId, qParam, explicitTab, openTopicDirectly || openProgramDirectly || openRPracticeDirectly, openOpts);
        }
      }
      return;
    }
    if (head === "dsa") {
      const tab = parts[1] || "home";
      const sub = parts[2] || null;
      if (tab === "graphlab") {
        navigateTo("java-algorithms", pushHistory);
        if (sub && typeof document !== "undefined") {
          const el = document.getElementById(`card-${sub}`);
          if (el && el.scrollIntoView) el.scrollIntoView({ behavior: "smooth" });
        }
        return;
      }
      if (tab === "practice" && sub && /^\d+$/.test(sub)) {
        selectedDsaNum = Number(sub);
        dsaPracticeViewMode = "detail";
      } else if (tab === "practice") {
        dsaPracticeViewMode = "directory";
      }
      navigateTo("dsa", pushHistory, { preserveDsaTab: true });
      if (typeof PBrainDsaViz !== "undefined" && PBrainDsaViz.initHub) {
        deferFinalSync = true;
        const mySeq = ++dsaRestoreSeq;
        PBrainDsaViz.initHub().then(() => {
          if (mySeq !== dsaRestoreSeq || appState.currentPage !== "dsa") return;
          const prevRestoring = isRestoringRoute;
          isRestoringRoute = true;
          try {
            if (tab === "visualizers" && sub) PBrainDsaViz.openTopicVisualizer(sub);
            else if (tab === "visualizers") PBrainDsaViz.setTab("visualizers", true);
            else if (tab === "lessons" && sub && PBrainDsaViz.openLesson) PBrainDsaViz.openLesson(sub);
            else if (tab === "lessons" && !sub && PBrainDsaViz.backToLessonDirectory) PBrainDsaViz.backToLessonDirectory();
            else if (tab === "practice" && sub && /^\d+$/.test(sub)) PBrainDsaViz.setTab("practice", false);
            else if (tab === "notes") {
              PBrainDsaViz.setTab("notes");
              if (sub && PBrainDsaViz.selectNoteTopic) PBrainDsaViz.selectNoteTopic(sub);
            } else {
              PBrainDsaViz.setTab(tab);
            }
          } finally {
            isRestoringRoute = prevRestoring;
          }
          syncUrlHash(false);
        });
      }
      return;
    }
    if (head === "practice") {
      const courseId = parts[1] || "all";
      const modeId = parts[2] || "coding_problems";
      const problemId = parts[3] || null;
      if (typeof PBrainPractice !== "undefined" && PBrainPractice.selectCourse) {
        const resolved = typeof PBrainPracticeEngine !== "undefined" ? PBrainPracticeEngine.resolveCourseId(courseId) : courseId;
        PBrainPractice.selectCourse(resolved, { mode: modeId, problemId });
      }
      navigateTo("practice", pushHistory);
      return;
    }
    if (head === "cyber-security") {
      navigateTo("cyber-security", pushHistory, { preserveCyberTab: !!parts[1] });
      if (parts[1] === "topic" && parts[2] && typeof CyberModule !== "undefined" && CyberModule.openInfoTopic) {
        CyberModule.openInfoTopic(parts[2]);
      } else if (parts[1] && typeof CyberModule !== "undefined" && CyberModule.setTab) {
        CyberModule.setTab(parts[1]);
      } else if (typeof CyberModule !== "undefined" && CyberModule.closeInfoTopic) {
        CyberModule.closeInfoTopic();
      }
      return;
    }
    if (head === "three-d-lab") {
      navigateTo("three-d-lab", pushHistory);
      if (parts[1] && typeof PBrain3D !== "undefined" && PBrain3D.selectScene) PBrain3D.selectScene(parts[1]);
      return;
    }
    if (head === "java-algorithms") {
      navigateTo("java-algorithms", pushHistory);
      if (parts[1] && typeof document !== "undefined") {
        const el = document.getElementById(`card-${parts[1]}`);
        if (el && el.scrollIntoView) el.scrollIntoView({ behavior: "smooth" });
      }
      return;
    }
    if (head === "interview-prep") {
      navigateTo("interview-prep", pushHistory);
      const seg1 = parts[1] || "";
      const seg2 = parts[2] || "";
      const resolvedSeg1 = (typeof PBrainInterview !== "undefined" && PBrainInterview.resolveCategoryId)
        ? PBrainInterview.resolveCategoryId(seg1)
        : null;
      const resolvedSeg2 = (typeof PBrainInterview !== "undefined" && PBrainInterview.resolveCategoryId)
        ? PBrainInterview.resolveCategoryId(seg2)
        : null;
      if (seg1 === "mcq" && seg2 && resolvedSeg2 && typeof InterviewModule !== "undefined" && InterviewModule.openMcqCategory) {
        InterviewModule.openMcqCategory(resolvedSeg2);
      } else if (seg1 === "mcq") {
        if (typeof InterviewModule !== "undefined" && InterviewModule.openDirectory) InterviewModule.openDirectory("all");
      } else if (seg1 === "group" && typeof InterviewModule !== "undefined" && InterviewModule.openDirectory) {
        InterviewModule.openDirectory(seg2 || "all");
      } else if (seg2 && (seg1 === "faq_guides" || seg1 === "technical" || seg1 === "hr") && typeof InterviewModule !== "undefined" && InterviewModule.openItem) {
        InterviewModule.openItem(seg1 === "faq_guides" ? "all" : seg1, seg2);
      } else if (seg1 && resolvedSeg1 && typeof InterviewModule !== "undefined" && InterviewModule.openMcqCategory) {
        InterviewModule.openMcqCategory(resolvedSeg1);
      } else if (seg1 && typeof InterviewModule !== "undefined" && InterviewModule.setTab) {
        InterviewModule.setTab(seg1);
      }
      return;
    }
    if (head === "roadmap") {
      navigateTo("roadmap", pushHistory);
      if (parts[1] && typeof CareerRoadmapModule !== "undefined" && CareerRoadmapModule.selectPath) CareerRoadmapModule.selectPath(parts[1]);
      return;
    }
    if (head === "quiz-zone") {
      navigateTo("quiz-zone", pushHistory);
      if (typeof QuizZoneModule !== "undefined") {
        if (parts[1] && QuizZoneModule.openSubject) QuizZoneModule.openSubject(parts[1], parts[2]);
        else if (QuizZoneModule.backToDashboard) QuizZoneModule.backToDashboard();
        else if (QuizZoneModule.openSubject) QuizZoneModule.openSubject("all");
      }
      return;
    }
    if (head === "mind-fresh") {
      const seg1 = parts[1] || "";
      const seg2 = parts[2] || "";
      navigateTo("mind-fresh", pushHistory);
      if (typeof PBrainMindFresh !== "undefined") {
        if (seg1 === "category" && seg2) {
          PBrainMindFresh.startCategory(seg2, false);
        } else if (["riddles", "memory", "missingwords", "memes"].includes(seg1)) {
          PBrainMindFresh.setTab(seg1, false);
        } else if (seg1 && PBrainMindFresh.CATEGORIES && PBrainMindFresh.CATEGORIES.some(c => c.id === seg1)) {
          PBrainMindFresh.startCategory(seg1, false);
        } else if (PBrainMindFresh.openHub) {
          PBrainMindFresh.openHub(false);
        }
      }
      return;
    }
    if (head === "compiler") {
      if (parts[1] && COMPILER_TEMPLATES[parts[1]]) compilerLang = parts[1];
      navigateTo("compiler", pushHistory);
      loadCompilerPreset(compilerPresetIdx || 0);
      return;
    }
    if (head === "learn") {
      activeTrackId = null;
      if (typeof PBrainCourseHub !== "undefined" && PBrainCourseHub.close) PBrainCourseHub.close(true);
      navigateTo("learn", pushHistory);
      return;
    }
    navigateTo(PAGE_META[head] ? head : "home", pushHistory);
  } finally {
    isRestoringRoute = false;
    if (!deferFinalSync) syncUrlHash(false);
  }
}

if (typeof window !== "undefined") {
  window.PBrainApp = {
    navigateTo,
    syncUrlHash,
    buildUrlHash,
    restoreFromUrlHash,
    isSessionAuthenticated,
    isFirebaseAuthenticated,
    isLocalWorkspaceMode,
    isAuthPage,
    validateAuthEmail,
    submitLoginForm,
    submitSignupForm,
    submitForgotPasswordForm,
    enterLocalWorkspace,
    renderAuthScreens,
    renderLoginScreen
  };
}

// Direct Launcher Helpers
function filterLearnAndOpen(category) {
  activeTrackId = null;
  if (typeof PBrainCourseHub !== "undefined" && PBrainCourseHub.close) PBrainCourseHub.close(true);
  activeLearnFilter = category || "All";
  activeLearnTier = "All";
  navigateTo("learn");
}
function openTrackInLearn(trackId, lessonId, initialFilter, explicitTab) {
  activeTrackId = trackId;
  navigateTo("learn");
  return PBrainCourseHub.open(trackId, lessonId, initialFilter, explicitTab);
}
function openLinuxModule(modId) {
  const lxMods = (typeof PBrainLinux !== "undefined" && Array.isArray(PBrainLinux.LINUX_MODULES)) ? PBrainLinux.LINUX_MODULES : [];
  const mod = lxMods.find(m => m.id === modId);
  if (!mod) { return openTrackInLearn("linux"); }
  if (mod.action === "interviews") { openCampusInterviewCategory("linux", "all"); return; }
  if (mod.action === "missions") {
    navigateTo("linux-terminal");
    if (typeof PBrainLinux !== "undefined" && PBrainLinux.setSubTab) PBrainLinux.setSubTab("terminal");
    return;
  }
  activeTrackId = "linux";
  navigateTo("learn");
  const targetTab = mod.action === "projects" ? "projects" : "lessons";
  return PBrainCourseHub.open("linux", null, null, targetTab).then(() => {
    if (typeof PBrainCourseHub !== "undefined" && PBrainCourseHub.openLinuxCurriculumModule) {
      PBrainCourseHub.openLinuxCurriculumModule(modId);
    }
  });
}
function openLessonReader(trackId) {
  activeTrackId = trackId;
  navigateTo("learn");
  return PBrainCourseHub.open(trackId);
}
function openDsaCourseHub() {
  navigateTo("dsa", true, { preserveDsaTab: false, resetScroll: true });
}
function openDsaCat(cat) {
  const rawCat = String(cat || "All").trim();
  const catMap = { arrays: "ARRAYS", strings: "STRINGS", linked_lists: "LINKED_LISTS", stack: "STACK", queue: "QUEUE", trees: "TREES", sorting: "SEARCHING_SORTING", searching_sorting: "SEARCHING_SORTING", graphs: "GRAPHS", all: "All" };
  activeDsaCat = catMap[rawCat.toLowerCase()] || rawCat || "All";
  dsaPracticeViewMode = "directory";
  navigateTo("dsa", true, { preserveDsaTab: true });
  PBrainDsaViz.initHub().then(() => PBrainDsaViz.setTab("practice", true));
}
function openDsaProblem(num) {
  selectedDsaNum = Number(num) || 1;
  dsaPracticeViewMode = "detail";
  lastDsaEditorKey = "";
  navigateTo("dsa", true, { preserveDsaTab: true });
  PBrainDsaViz.initHub().then(() => PBrainDsaViz.setTab("practice", false));
}
function openRoadmapPath(pathId) { navigateTo("roadmap"); CareerRoadmapModule.selectPath(pathId || "full_stack"); }
function openInterviewTab(tabId) { navigateTo("interview-prep"); InterviewModule.setTab(tabId || "mcq"); }
function openInterviewGroup(groupId) { navigateTo("interview-prep"); if (InterviewModule.openDirectory) InterviewModule.openDirectory(groupId || "all"); }
function openCampusInterviewCategory(catId, mode) {
  navigateTo("interview-prep");
  if (typeof InterviewModule !== "undefined" && InterviewModule.openMcqCategory) {
    InterviewModule.openMcqCategory(catId, { mode: mode || "all" });
  }
}
function openPracticeMode(modeId) {
  if (typeof PBrainPractice !== "undefined" && PBrainPractice.setMode) {
    PBrainPractice.setMode(modeId || "coding_problems");
  }
  navigateTo("practice");
}
function openQuizSubject(subjId, diff) {
  navigateTo("quiz-zone");
  QuizZoneModule.openSubject(subjId || "all", diff);
}
function openMindFreshTab(tabId) {
  navigateTo("mind-fresh", true, { resetScroll: true });
  if (typeof PBrainMindFresh !== "undefined") {
    if (tabId === "puzzles") PBrainMindFresh.startCategory("LOGIC_PUZZLES", false);
    else if (tabId === "riddles") PBrainMindFresh.setTab("riddles", false);
    else if (["memory", "missingwords", "memes"].includes(tabId)) PBrainMindFresh.setTab(tabId, false);
    else if (PBrainMindFresh.CATEGORIES && PBrainMindFresh.CATEGORIES.some(c => c.id === tabId)) {
      PBrainMindFresh.startCategory(tabId, false);
    } else if (PBrainMindFresh.openHub) {
      PBrainMindFresh.openHub(false);
    }
  }
}

// ============================================================================
// Home Screen, Stats & 1,670-Item Global Search
// ============================================================================
let activeLearnFilter = "All", activeLearnTier = "All", activeTrackId = null;
let cachedSearchIndex = null;

function computeMasterySummary() {
  const cDone = appState.completedTrackIds.length;
  const mDone = (appState.completedMilestones || []).length;
  const dDone = appState.solvedDsaNumbers.length;
  const gDone = appState.ranAlgoIds.length;
  const lDone = appState.completedMissions.length;
  const totalUnits = TRACKS.length + 10 + 5 + PBrainLinux.MISSIONS.length;
  const earnedUnits = cDone + Math.min(10, dDone) + gDone + lDone + Math.min(6, mDone);
  const pct = Math.min(100, Math.round((earnedUnits / totalUnits) * 100));
  const tier = pct >= 85 ? "Master" : pct >= 60 ? "Proficient" : pct >= 35 ? "Builder" : pct >= 12 ? "Apprentice" : "Explorer";
  return { cDone, mDone, dDone, gDone, lDone, pct, tier };
}

function renderHomeStats() {
  const m = computeMasterySummary();
  const sumEl = document.getElementById("homeProgressSummary");
  if (sumEl) sumEl.textContent = `Mastery: ${m.pct}% (${m.tier})`;
  const sl = document.getElementById("homeStatLessons");
  const sq = document.getElementById("homeStatQuiz");
  const ss = document.getElementById("homeStatSolved");
  if (sl) sl.textContent = String(m.cDone);
  if (sq) sq.textContent = `${appState.quizScore} XP`;
  if (ss) ss.textContent = String(m.dDone);
}

function renderHomePage() {
  const langs = [
    { id: "lang_c", label: "C", badge: "C", color: "#2563EB" },
    { id: "lang_cpp", label: "C++", badge: "C++", color: "#7C3AED" },
    { id: "lang_java", label: "Java", badge: "☕", color: "#D97706" },
    { id: "lang_python", label: "Python", badge: "Py", color: "#059669" },
    { id: "lang_html_css", label: "HTML", badge: "H5", color: "#E11D48" },
    { id: "lang_html_css_css", label: "CSS", badge: "C3", color: "#0284C7", target: "lang_html_css", filter: "CSS" },
    { id: "r_programming", label: "R", badge: "R", color: "#0369A1" },
    { id: "cyber_security", label: "Cyber", badge: "🛡️", color: "#0F766E" }
  ];
  document.getElementById("homeLangStrip").innerHTML = langs.map(l => {
    const clickAction = l.id === "cyber_security"
      ? "navigateTo('cyber-security')"
      : l.filter
        ? `openTrackInLearn('${l.target || l.id}', null, '${l.filter}')`
        : `openTrackInLearn('${l.target || l.id}')`;
    return `<button class="lang-pill-card" onclick="${clickAction}" type="button">
      <div class="lang-emblem" style="background:${l.color};">${l.badge}</div>
      <span>${escapeHtml(l.label)}</span>
    </button>`;
  }).join("");
  renderHomeStats();
}

function routeSearchHitByIdx(idx) {
  const item = (window._pbrainSearchHits || [])[idx];
  if (!item) return;
  routeSearchHit(item.kind, item.course, item.id, item.title);
}

function routeSearchHit(kind, course, id, title) {
  if (course === "cyber" || String(kind || "").includes("Cyber")) {
    navigateTo("cyber-security");
    if (id && typeof CyberModule !== "undefined" && CyberModule.openInfoTopic && (/^\d+$/.test(String(id)) || String(id).startsWith("topic_"))) {
      CyberModule.openInfoTopic(id);
    }
    return;
  }
  if (course === "roadmap" || kind === "Roadmap") { openRoadmapPath(id); return; }
  if (course === "quiz" || kind === "Quiz Zone") { navigateTo("quiz-zone"); return; }
  if (kind === "DSA Problem") {
    const m = String(id).match(/\d+/);
    openDsaProblem(m ? Number(m[0]) : 1);
    return;
  }
  if (kind === "DSA Topic" || kind === "DSA Sheet" || course === "dsa") {
    navigateTo("dsa");
    PBrainDsaViz.initHub().then(() => {
      if (kind === "DSA Topic" && id && PBrainDsaViz.openTopicVisualizer) {
        PBrainDsaViz.openTopicVisualizer(id);
      } else {
        PBrainDsaViz.setTab(kind === "DSA Sheet" ? "notes" : "visualizers");
        if (kind === "DSA Topic" && id) PBrainDsaViz.selectTopic(id);
      }
    });
    return;
  }
  const track = TRACKS.find(t => t.dataFile === course || t.id === course);
  if (track) { openTrackInLearn(track.id, id); return; }
  navigateTo("learn");
}

async function handleGlobalSearch(rawQuery) {
  const q = rawQuery.trim().toLowerCase();
  const box = document.getElementById("homeSearchResults");
  if (!box) return;
  if (!q) { box.style.display = "none"; return; }

  if (!cachedSearchIndex) {
    try { cachedSearchIndex = await PBrainDataLoader.loadSearchIndex(); } catch (_) { cachedSearchIndex = []; }
  }
  const searchPool = Array.isArray(cachedSearchIndex) ? cachedSearchIndex : [];
  const matchedItems = searchPool.filter(item =>
    (item.title || "").toLowerCase().includes(q) || (item.sub || "").toLowerCase().includes(q) || (item.course || "").toLowerCase().includes(q)
  ).slice(0, 14);
  window._pbrainSearchHits = matchedItems;

  const ivCategories = (typeof PBrainInterview !== "undefined" && PBrainInterview.getCategoryMetaList)
    ? PBrainInterview.getCategoryMetaList()
    : [];
  const matchedIvCats = ivCategories.filter(c =>
    c.title.toLowerCase().includes(q) ||
    c.short.toLowerCase().includes(q) ||
    c.id.toLowerCase().includes(q) ||
    String(c.keywords || "").toLowerCase().includes(q) ||
    (q.includes("interview") && (c.group === "placement" || c.title.toLowerCase().includes("interview")))
  ).slice(0, 6);

  const lxModules = (typeof PBrainLinux !== "undefined" && Array.isArray(PBrainLinux.LINUX_MODULES))
    ? PBrainLinux.LINUX_MODULES.filter(m =>
        m.title.toLowerCase().includes(q) ||
        m.desc.toLowerCase().includes(q) ||
        m.level.toLowerCase().includes(q) ||
        (m.filterKeywords || []).some(k => k.toLowerCase().includes(q))
      ).slice(0, 5)
    : [];

  const hits = [
    ...lxModules.map(m =>
      `<button class="quick-tile" type="button" onclick="openLinuxModule('${escapeHtml(m.id)}')"><span class="tile-title">${m.icon} Linux Module ${m.number}: ${escapeHtml(m.title)}</span><span class="tile-sub">${escapeHtml(m.level)} • ${escapeHtml(m.desc)}</span></button>`),
    ...matchedIvCats.map(c =>
      `<button class="quick-tile" type="button" onclick="openCampusInterviewCategory('${escapeHtml(c.id)}', 'all')"><span class="tile-title">${escapeHtml(c.icon)} Interview MCQs: ${escapeHtml(c.title)}</span><span class="tile-sub">50 Verified MCQs • Options, Feedback &amp; Explanations</span></button>`),
    ...ALGORITHMS.filter(a => a.title.toLowerCase().includes(q)).map(a =>
      `<button class="quick-tile" type="button" onclick="navigateTo('java-algorithms')"><span class="tile-title">Graph Lab: ${escapeHtml(a.title)}</span><span class="tile-sub">${escapeHtml(a.subtitle)}</span></button>`),
    ...THREE_D_SCENES.filter(s => s.titleEn.toLowerCase().includes(q) || s.titleKn.includes(q)).map(s =>
      `<button class="quick-tile" type="button" onclick="navigateTo('three-d-lab');PBrain3D.selectScene('${s.id}')"><span class="tile-title">3D Scene: ${escapeHtml(s.titleEn)}</span><span class="tile-sub">${escapeHtml(s.descEn)}</span></button>`),
    ...TRACKS.filter(t => t.title.toLowerCase().includes(q) || t.summary.toLowerCase().includes(q)).slice(0, 4).map(t =>
      `<button class="quick-tile" type="button" onclick="openTrackInLearn('${t.id}')"><span class="tile-title">Course: ${escapeHtml(t.title)}</span><span class="tile-sub">${escapeHtml(t.summary)}</span></button>`),
    ...matchedItems.map((item, idx) =>
      `<button class="quick-tile" type="button" onclick="routeSearchHitByIdx(${idx})">
        <span class="tile-title">${escapeHtml(item.kind)}: ${escapeHtml(item.title)}</span>
        <span class="tile-sub">${escapeHtml(item.sub)}</span>
      </button>`)
  ];

  box.style.display = "grid";
  box.innerHTML = hits.length ? hits.join("") : `<div class="card">No matching topics for "${escapeHtml(q)}" across 1,670+ lessons, DSA &amp; 3D labs.</div>`;
}

// ============================================================================
// Web Speech API Voice Search (English + Kannada + Permission & Fallback)
// ============================================================================
const PBrainVoiceSearch = (() => {
  const LANG_MODES = [
    { code: "en-IN", shortLabel: "EN", label: "English", placeholder: "Search languages, topics, or tap mic..." },
    { code: "kn-IN", shortLabel: "ಕನ್ನಡ", label: "Kannada", placeholder: "Search topics or speak in ಕನ್ನಡ / English..." }
  ];
  let langIdx = 0;
  let listening = false;
  let recognition = null;
  let clearTimer = null;

  function currentLangMode() {
    return LANG_MODES[langIdx] || LANG_MODES[0];
  }

  function getSpeechRecognitionCtor() {
    if (typeof window === "undefined") return null;
    return window.SpeechRecognition || window.webkitSpeechRecognition || null;
  }

  function setStatus(message, kind = "info", autoClearMs = 0) {
    const banner = document.getElementById("homeVoiceStatus");
    if (!banner) return;
    clearTimeout(clearTimer);
    if (!message) {
      banner.style.display = "none";
      banner.textContent = "";
      banner.className = "voice-status-banner";
      return;
    }
    banner.textContent = message;
    banner.className = `voice-status-banner ${kind}`;
    banner.style.display = "block";
    if (autoClearMs > 0) {
      clearTimer = setTimeout(() => setStatus("", "info", 0), autoClearMs);
    }
  }

  function syncUi() {
    const micBtn = document.getElementById("homeVoiceSearchBtn");
    const langBtn = document.getElementById("homeVoiceLangBtn");
    const inp = document.getElementById("homeSearchInput");
    const mode = currentLangMode();
    if (micBtn) {
      micBtn.classList.toggle("is-listening", listening);
      micBtn.setAttribute("aria-pressed", String(listening));
      micBtn.setAttribute("aria-label", listening ? "Stop voice search" : `Start voice search (${mode.label})`);
    }
    if (langBtn) {
      langBtn.textContent = mode.shortLabel;
      langBtn.classList.toggle("is-kannada", mode.code === "kn-IN");
      langBtn.title = `Voice language: ${mode.label} (click to switch)`;
    }
    if (inp) {
      inp.placeholder = mode.placeholder;
    }
  }

  function stop() {
    listening = false;
    try { if (recognition && typeof recognition.stop === "function") recognition.stop(); } catch (_) {}
    syncUi();
  }

  function toggleLanguage() {
    if (listening) stop();
    langIdx = (langIdx + 1) % LANG_MODES.length;
    syncUi();
    setStatus(`Voice input language set to ${currentLangMode().label}. Tap the microphone to speak.`, "info", 3200);
  }

  async function requestMicrophonePermission() {
    if (typeof navigator === "undefined" || !navigator.mediaDevices || typeof navigator.mediaDevices.getUserMedia !== "function") {
      return { ok: true, skippedProbe: true };
    }
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      if (stream && typeof stream.getTracks === "function") {
        stream.getTracks().forEach(t => { try { t.stop(); } catch (_) {} });
      }
      return { ok: true };
    } catch (err) {
      const name = err && err.name ? err.name : "";
      if (name === "NotAllowedError" || name === "PermissionDeniedError" || name === "SecurityError") {
        return {
          ok: false,
          message: "Microphone permission was denied. Allow microphone access in browser settings or use keyboard search above."
        };
      }
      if (name === "NotFoundError" || name === "DevicesNotFoundError") {
        return {
          ok: false,
          message: "No microphone detected on this device. Please type your query in the search bar."
        };
      }
      if (name === "NotReadableError") {
        return {
          ok: false,
          message: "Microphone is busy in another app. Close other audio apps or type in the search bar."
        };
      }
      return {
        ok: false,
        message: "Unable to access microphone. Please use normal keyboard search in the bar above."
      };
    }
  }

  async function start() {
    if (listening) {
      stop();
      setStatus("Voice search stopped. You can edit the search bar text or type directly.", "info", 3000);
      return false;
    }

    const SpeechCtor = getSpeechRecognitionCtor();
    const inp = document.getElementById("homeSearchInput");
    if (!SpeechCtor) {
      setStatus("Speech recognition is not supported in this browser. Type in the search bar above to search with your keyboard.", "error", 0);
      if (inp && typeof inp.focus === "function") inp.focus();
      return false;
    }

    setStatus(`Requesting microphone permission (${currentLangMode().label})...`, "info", 0);
    const perm = await requestMicrophonePermission();
    if (!perm.ok) {
      setStatus(perm.message, "error", 0);
      if (inp && typeof inp.focus === "function") inp.focus();
      return false;
    }

    try {
      recognition = new SpeechCtor();
      const mode = currentLangMode();
      recognition.lang = mode.code;
      recognition.interimResults = true;
      recognition.continuous = false;
      recognition.maxAlternatives = 1;

      let receivedTranscript = false;
      listening = true;
      syncUi();
      setStatus(`Listening in ${mode.label}... Speak now.`, "listening", 0);

      recognition.onresult = event => {
        if (!event || !event.results) return;
        let combined = "";
        let hasFinal = false;
        for (let i = 0; i < event.results.length; i++) {
          const item = event.results[i];
          if (item && item[0] && item[0].transcript) {
            combined += item[0].transcript;
          }
          if (item && item.isFinal) hasFinal = true;
        }
        const cleaned = combined.trim();
        if (!cleaned) return;
        receivedTranscript = true;
        if (inp) {
          inp.value = cleaned;
          if (typeof inp.focus === "function") inp.focus();
        }
        handleGlobalSearch(cleaned);
        if (hasFinal) {
          setStatus(`Recognized (${mode.label}): "${cleaned}" — you can edit text above anytime.`, "success", 4500);
        } else {
          setStatus(`Listening (${mode.label}): "${cleaned}"`, "listening", 0);
        }
      };

      recognition.onerror = event => {
        listening = false;
        syncUi();
        const code = (event && event.error) || "unknown";
        if (code === "not-allowed" || code === "service-not-allowed") {
          setStatus("Microphone access blocked. Enable mic permission in browser settings or type in the search bar.", "error", 0);
        } else if (code === "audio-capture") {
          setStatus("No working microphone found. Please type your search query above.", "error", 0);
        } else if (code === "no-speech") {
          setStatus("No speech detected. Tap the microphone to try again or type above.", "error", 4500);
        } else if (code === "language-not-supported") {
          setStatus(`${mode.label} speech recognition is not supported on this device. Switch language or use keyboard search.`, "error", 0);
        } else if (code === "network") {
          setStatus("Speech service network error. Check your connection or type in the search bar.", "error", 0);
        } else {
          setStatus(`Voice input stopped (${code}). Use keyboard search above as fallback.`, "error", 4500);
        }
      };

      recognition.onend = () => {
        const wasListening = listening;
        listening = false;
        syncUi();
        if (wasListening && !receivedTranscript) {
          const banner = document.getElementById("homeVoiceStatus");
          if (banner && !banner.classList.contains("error")) {
            setStatus("Voice capture ended. Tap the mic to speak again or edit the search bar.", "info", 3500);
          }
        }
      };

      recognition.start();
      return true;
    } catch (err) {
      listening = false;
      syncUi();
      setStatus("Could not start voice search in this browser. Type your search in the bar above.", "error", 0);
      return false;
    }
  }

  function init() {
    syncUi();
    const micBtn = document.getElementById("homeVoiceSearchBtn");
    const langBtn = document.getElementById("homeVoiceLangBtn");
    if (micBtn) micBtn.addEventListener("click", () => { start(); });
    if (langBtn) langBtn.addEventListener("click", () => { toggleLanguage(); });
  }

  return {
    init,
    start,
    stop,
    toggleLanguage,
    getLanguage: () => currentLangMode().code,
    isListening: () => listening
  };
})();

if (typeof window !== "undefined") {
  window.PBrainVoiceSearch = PBrainVoiceSearch;
}

// ============================================================================
// Learn Curriculum Page (Delegated to PBrainLearn — LearnScreen.kt Parity)
// ============================================================================
function renderLearnPage() {
  if (typeof PBrainLearn !== "undefined" && PBrainLearn.render) {
    PBrainLearn.render();
  }
}

function setLearnFilter(f) { activeLearnFilter = f; renderLearnPage(); }
function setLearnTier(tr) { activeLearnTier = tr; renderLearnPage(); }

function toggleTrackComplete(trackId) {
  const t = TRACKS.find(x => x.id === trackId);
  if (!appState.completedTrackIds.includes(trackId)) {
    appState.completedTrackIds.push(trackId);
    if (t) {
      recordActivity(`Completed course: ${t.title}`, {
        id: `course_${t.id}_${Date.now()}`,
        title: `Completed ${t.title}`,
        languageId: t.langKey || t.id,
        languageLabel: t.short || t.title,
        status: "COMPLETED",
        detail: `${t.lessons} lessons`
      });
    }
  } else {
    appState.completedTrackIds = appState.completedTrackIds.filter(x => x !== trackId);
    saveAppState();
  }
  renderLearnPage();
  if (activeTrackId === trackId) PBrainCourseHub.refresh();
  renderProgressAndProfile();
  renderHomeStats();
}

// ============================================================================
// Practice Zone (Delegated to PBrainPractice — CodingPracticeScreen.kt Parity)
// ============================================================================
function renderPracticePage() {
  if (typeof PBrainPractice !== "undefined" && PBrainPractice.render) {
    PBrainPractice.render();
  }
}

function setPracticeMode(m) {
  if (typeof PBrainPractice !== "undefined" && PBrainPractice.setMode) {
    PBrainPractice.setMode(m);
  }
}

// ============================================================================
// DSA 37 Problems (Backed by data/dsa.json + PBrainCompiler.execute)
// ============================================================================
let activeDsaCat = "All", activeDsaDiff = "ALL", selectedDsaNum = 1, dsaLang = "JAVA";
let dsaPracticeViewMode = "directory"; // directory | detail
let dsaPracticeSearchQuery = "";
let lastDsaEditorKey = "";
let cachedDsaPractice = null;

function mapDsaLangKey(k) {
  if (k === "PYTHON") return "python";
  if (k === "CPP") return "cpp";
  if (k === "C") return "c";
  return "java";
}

function renderDsaTestResultsHtml(graded) {
  if (!graded || !Array.isArray(graded.results) || !graded.results.length) return "";
  return `
    <div class="prac-testcase-card" data-testid="dsa_testcase_results">
      <div class="prac-testcase-head">
        <strong>Test Case Results: ${graded.passedCount} / ${graded.totalCount} Passed</strong>
        <span class="diff-badge ${graded.allPassed ? "done" : ""}">${graded.allPassed ? "✓ All Passed" : "Review Failures"}</span>
      </div>
      <div class="prac-testcase-list">
        ${graded.results.map(tc => `
          <div class="prac-testcase-row ${tc.passed ? "is-pass" : "is-fail"}">
            <div class="prac-testcase-row-top">
              <span style="font-weight:800;">${tc.passed ? "✓" : "✕"} ${escapeHtml(tc.label)}</span>
              <span class="diff-badge ${tc.passed ? "done" : ""}">${tc.passed ? "PASS" : "FAIL"}</span>
            </div>
            ${tc.stdin ? `<div class="prac-tc-io"><strong>Input:</strong> <code>${escapeHtml(tc.stdin)}</code></div>` : ""}
            <div class="prac-tc-io"><strong>Expected:</strong> <code>${escapeHtml(tc.expectedOutput || "(none)")}</code></div>
            <div class="prac-tc-io"><strong>Actual:</strong> <code>${escapeHtml(tc.actualOutput || "(empty)")}</code></div>
            ${tc.error ? `<div class="prac-tc-err">${escapeHtml(tc.error)}</div>` : ""}
          </div>
        `).join("")}
      </div>
    </div>
  `;
}

function getDsaDiffMeta(diffRaw) {
  const d = String(diffRaw || "").toUpperCase();
  if (d === "BEGINNER" || d === "EASY") return { label: "Beginner", cls: "is-easy" };
  if (d === "INTERMEDIATE" || d === "MEDIUM") return { label: "Intermediate", cls: "is-medium" };
  if (d === "ADVANCED" || d === "HARD") return { label: "Advanced", cls: "is-hard" };
  return { label: d || "Core", cls: "is-core" };
}

function getDsaPracticeList(practiceList) {
  if (Array.isArray(practiceList) && practiceList.length) cachedDsaPractice = practiceList;
  return cachedDsaPractice || (typeof PBrainDsaViz !== "undefined" && PBrainDsaViz.getDataset && PBrainDsaViz.getDataset()?.practice) || [];
}

function setDsaPracticeViewMode(mode) {
  dsaPracticeViewMode = mode === "detail" ? "detail" : "directory";
}

function renderDsaPage(practiceList) {
  const problems = getDsaPracticeList(practiceList);
  if (!problems.length) {
    PBrainDataLoader.loadDsa().then(d => { cachedDsaPractice = d.practice || []; renderDsaPage(); }).catch(() => {});
    return;
  }

  const activeEl = typeof document !== "undefined" ? document.activeElement : null;
  const focusId = activeEl && activeEl.id ? activeEl.id : null;
  const focusSelStart = focusId && typeof activeEl.selectionStart === "number" ? activeEl.selectionStart : null;

  const dirView = document.getElementById("dsaPracticeDirectoryView");
  const detailView = document.getElementById("dsaPracticeDetailView");
  const isDetail = dsaPracticeViewMode === "detail";
  if (dirView) dirView.style.display = isDetail ? "none" : "flex";
  if (detailView) detailView.style.display = isDetail ? "flex" : "none";

  const solvedNums = Array.isArray(appState.solvedDsaNumbers) ? appState.solvedDsaNumbers : [];
  const cats = ["All", ...new Set(problems.map(p => p.category))];
  const qNorm = String(dsaPracticeSearchQuery || "").trim().toLowerCase();
  const hasFilter = activeDsaCat !== "All" || activeDsaDiff !== "ALL" || !!qNorm;

  const filtered = problems.filter(p => {
    const okCat = activeDsaCat === "All" || String(p.category || "").toUpperCase() === String(activeDsaCat || "").toUpperCase();
    const okDiff = activeDsaDiff === "ALL" || String(p.difficulty || "").toUpperCase() === activeDsaDiff;
    const okSearch = !qNorm || [
      `#${p.number}`,
      String(p.number || ""),
      p.id || "",
      p.title || "",
      p.description || "",
      String(p.category || "").replace(/_/g, " "),
      p.difficulty || ""
    ].join(" ").toLowerCase().includes(qNorm);
    return okCat && okDiff && okSearch;
  });

  const heroHost = document.getElementById("dsaPracticeHeroHost");
  const useArt = typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.renderProgramCardHtml && PBrainCLessonArt.renderSectionHeroHtml;
  const diffDefs = [
    { id: "ALL", label: "All" },
    { id: "BEGINNER", label: "Beginner" },
    { id: "INTERMEDIATE", label: "Intermediate" },
    { id: "ADVANCED", label: "Advanced" }
  ];

  if (heroHost && useArt) {
    heroHost.innerHTML = PBrainCLessonArt.renderSectionHeroHtml({
      testId: "dsa_practice_header",
      badgeText: "DSA",
      isPrograms: true,
      heading: `DSA Practice – ${problems.length} Problems`,
      subtitle: `${hasFilter ? `Showing ${filtered.length} of ${problems.length} problems • ` : ""}${solvedNums.length}/${problems.length} solved • Arrays, Strings, Linked Lists, Stacks, Queues, Trees, Sorting & Graphs`,
      searchId: "dsaPracticeSearchInput",
      searchName: "pbrain_dsa_practice_search",
      searchValue: dsaPracticeSearchQuery,
      searchPlaceholder: `Search ${problems.length} DSA problems...`,
      onSearch: "setDsaPracticeSearch(this.value)",
      levelAriaLabel: "Filter DSA problems by difficulty",
      levelChips: diffDefs.map(d => ({
        label: d.label,
        active: activeDsaDiff === d.id,
        onClick: `setDsaDiff('${d.id}')`
      }))
    });
  }

  const catHost = document.getElementById("dsaCategoryChips");
  if (catHost) {
    catHost.innerHTML = cats.map(c => {
      const count = c === "All" ? problems.length : problems.filter(x => x.category === c).length;
      const isAct = String(activeDsaCat || "").toUpperCase() === String(c || "").toUpperCase();
      return `<button class="chip ${isAct ? "active" : ""}" data-testid="dsa_prac_cat_${escapeHtml(c)}" onclick="setDsaCat('${escapeHtml(c)}')" type="button">${escapeHtml(c.replace(/_/g, " "))} (${count})</button>`;
    }).join("");
  }

  const diffHost = document.getElementById("dsaDifficultyChips");
  if (diffHost) {
    diffHost.innerHTML = diffDefs.map(d =>
      `<button class="chip ${activeDsaDiff === d.id ? "active" : ""}" data-testid="dsa_prac_diff_${d.id}" onclick="setDsaDiff('${d.id}')" type="button">${escapeHtml(d.id === "ALL" ? "All Levels" : d.label)}</button>`
    ).join("");
  }

  const solvedBadge = document.getElementById("dsaSolvedCountBadge");
  if (solvedBadge) solvedBadge.textContent = `${solvedNums.length} / ${problems.length} Solved`;

  const resetBtn = document.getElementById("dsaPracticeResetBtn");
  if (resetBtn) resetBtn.style.display = hasFilter ? "inline-flex" : "none";

  const rangePill = document.getElementById("dsaPracticeRangePill");
  if (rangePill) {
    rangePill.textContent = filtered.length ? `1–${filtered.length} of ${problems.length}` : `0 of ${problems.length}`;
  }

  const listEl = document.getElementById("dsaProblemsList");
  if (listEl) {
    if (!filtered.length) {
      listEl.innerHTML = `
        <div class="card dsa-prac-empty-card">
          <div class="section-title">No Matching DSA Problems</div>
          <p class="section-sub">Try clearing your search, category, or difficulty filter to see all ${problems.length} problems.</p>
          <button class="btn btn-outline" style="align-self:flex-start;" onclick="resetDsaPracticeFilters()" type="button">Reset Filters</button>
        </div>`;
    } else if (useArt) {
      listEl.innerHTML = filtered.map(p => {
        const origIdx = Math.max(0, problems.indexOf(p));
        const solved = solvedNums.includes(p.number);
        const diffMeta = getDsaDiffMeta(p.difficulty);
        const art = PBrainCLessonArt.getDsaPracticeCardAssets
          ? PBrainCLessonArt.getDsaPracticeCardAssets(p, origIdx)
          : PBrainCLessonArt.getCourseCardAssets("dsa", p, origIdx, "p", "#4F46E5");
        return PBrainCLessonArt.renderProgramCardHtml({
          courseKey: "dsa",
          item: p,
          idx: origIdx,
          accent: "#4F46E5",
          art,
          badgeText: `PROBLEM • #${p.number}`,
          diffLabel: diffMeta.label.toUpperCase(),
          diffClass: diffMeta.cls,
          title: p.title,
          shortDesc: p.description || "",
          actionLabel: "View Problem",
          isDone: solved,
          dataTestId: `dsa_practice_card_${p.number}`,
          dataId: p.id || `dsa_p${p.number}`,
          onClick: `selectDsa(${p.number})`
        });
      }).join("");
    } else {
      listEl.innerHTML = filtered.map(p => {
        const solved = solvedNums.includes(p.number);
        return `<button class="dsa-list-item ${p.number === selectedDsaNum ? "selected" : ""}" data-testid="dsa_practice_card_${p.number}" onclick="selectDsa(${p.number})" type="button">
          <div><div style="font-weight:700;font-size:0.84rem;">#${p.number} ${escapeHtml(p.title)}</div><div class="section-sub">${escapeHtml(p.category)} • ${escapeHtml(p.difficulty)}</div></div>
          <span class="diff-badge ${solved ? "done" : ""}">${solved ? "✓ Solved" : "Open"}</span></button>`;
      }).join("");
    }
  }

  // Restore focus cleanly when typing in the hero search box
  if (!isDetail && focusId === "dsaPracticeSearchInput") {
    const newInp = document.getElementById("dsaPracticeSearchInput");
    if (newInp) {
      newInp.focus();
      if (focusSelStart !== null && typeof newInp.setSelectionRange === "function") {
        try { newInp.setSelectionRange(focusSelStart, focusSelStart); } catch (_) {}
      }
    }
  }

  // Populate full-screen detail view fields (always kept synced)
  const p = problems.find(x => x.number === selectedDsaNum) || filtered[0] || problems[0];
  if (!p) return;
  const pIdx = Math.max(0, problems.indexOf(p));
  const isSolved = solvedNums.includes(p.number);
  const diffMeta = getDsaDiffMeta(p.difficulty);

  const posPill = document.getElementById("dsaDetailPosPill");
  if (posPill) posPill.textContent = `Problem #${p.number} of ${problems.length}`;

  const badgesEl = document.getElementById("dsaDetailBadges");
  if (badgesEl) {
    badgesEl.innerHTML = `
      <span class="c-prog-num-badge">#${p.number}</span>
      <span class="c-prog-diff-badge ${diffMeta.cls}">${escapeHtml(diffMeta.label.toUpperCase())}</span>
      <span class="c-prog-cat-badge">${escapeHtml(String(p.category || "").replace(/_/g, " "))}</span>
      ${p.id ? `<span class="c-prog-id-pill">ID: ${escapeHtml(String(p.id))}</span>` : ""}`;
  }

  const prevDisabled = pIdx <= 0;
  const nextDisabled = pIdx >= problems.length - 1;
  ["dsaPrevProblemBtn", "dsaPrevProblemFooterBtn"].forEach(id => {
    const btn = document.getElementById(id);
    if (btn) btn.disabled = prevDisabled;
  });
  ["dsaNextProblemBtn", "dsaNextProblemFooterBtn"].forEach(id => {
    const btn = document.getElementById(id);
    if (btn) btn.disabled = nextDisabled;
  });

  const titleEl = document.getElementById("dsaDetailTitle");
  if (titleEl) titleEl.textContent = `#${p.number}. ${p.title}`;
  const metaEl = document.getElementById("dsaDetailMeta");
  if (metaEl) metaEl.textContent = `${String(p.category || "").replace(/_/g, " ")} • ${p.difficulty}`;
  const statusEl = document.getElementById("dsaDetailStatus");
  if (statusEl) {
    statusEl.textContent = isSolved ? "✓ Solved" : "Ready";
    statusEl.className = isSolved ? "diff-badge done" : "diff-badge";
  }
  const promptEl = document.getElementById("dsaDetailPrompt");
  if (promptEl) promptEl.textContent = p.description || "";
  const ioEl = document.getElementById("dsaDetailIo");
  if (ioEl) {
    const tcCount = Array.isArray(p.testCases) && p.testCases.length ? p.testCases.length : 1;
    ioEl.innerHTML = `<div><strong>Sample Stdin:</strong> <code>${escapeHtml(p.sampleInput || "(none)")}</code></div><div><strong>Expected Stdout:</strong> <code>${escapeHtml(p.expectedOutput || "")}</code></div><div class="section-sub" style="margin-top:4px;">${tcCount} Automated Test Case${tcCount === 1 ? "" : "s"}</div>`;
  }

  ["C", "CPP", "JAVA", "PYTHON"].forEach(lk => {
    const btn = document.getElementById(`dsaLangBtn-${lk}`);
    if (btn) btn.classList.toggle("active", dsaLang === lk);
  });

  const editorKey = `${p.number}:${dsaLang}`;
  if (editorKey !== lastDsaEditorKey) {
    lastDsaEditorKey = editorKey;
    const starter = (p.starterCodeByLanguage && p.starterCodeByLanguage[dsaLang]) || "";
    const codeBox = document.getElementById("dsaCodeBox");
    if (codeBox) codeBox.value = starter;
    const stdinBox = document.getElementById("dsaStdinBox");
    if (stdinBox) stdinBox.value = p.sampleInput || "";
  }

  const expBox = document.getElementById("dsaExplanationBox");
  if (expBox) {
    if (p.explanation) {
      expBox.style.display = "flex";
      expBox.innerHTML = `<span aria-hidden="true">💡</span><span><strong>Approach &amp; Complexity:</strong> ${escapeHtml(p.explanation)}</span>`;
    } else {
      expBox.style.display = "none";
      expBox.innerHTML = "";
    }
  }

  const visualBtn = document.getElementById("dsaOpenVisualBtn");
  if (visualBtn) {
    const algoMap = { 33: "dijkstra", 34: "kruskal", 35: "prim", 36: "topological_sort", 37: "bellman_ford" };
    const algoId = algoMap[p.number];
    visualBtn.style.display = algoId ? "inline-flex" : "none";
    if (algoId) {
      visualBtn.onclick = () => {
        navigateTo("java-algorithms");
        setTimeout(() => { const el = document.getElementById(`card-${algoId}`); if (el) el.scrollIntoView({ behavior: "smooth" }); }, 80);
      };
    }
  }
}

function setDsaCat(c) { activeDsaCat = c || "All"; renderDsaPage(); syncUrlHash(false); }
function setDsaDiff(d) { activeDsaDiff = d || "ALL"; renderDsaPage(); syncUrlHash(false); }
function setDsaPracticeSearch(q) { dsaPracticeSearchQuery = q || ""; renderDsaPage(); }
function resetDsaPracticeFilters() {
  activeDsaCat = "All";
  activeDsaDiff = "ALL";
  dsaPracticeSearchQuery = "";
  renderDsaPage();
  syncUrlHash(false);
}
function setDsaLang(lk) {
  dsaLang = lk;
  lastDsaEditorKey = "";
  renderDsaPage();
  syncUrlHash(false);
}
function selectDsa(num) {
  selectedDsaNum = Number(num) || 1;
  dsaPracticeViewMode = "detail";
  lastDsaEditorKey = "";
  const outBox = document.getElementById("dsaOutputBox");
  if (outBox) outBox.style.display = "none";
  const trBox = document.getElementById("dsaTestResultsBox");
  if (trBox) trBox.innerHTML = "";
  const vp = typeof document !== "undefined" ? document.getElementById("mainViewport") : null;
  if (vp) vp.scrollTop = 0;
  renderDsaPage();
  syncUrlHash(false);
}
function backToDsaPracticeDirectory() {
  dsaPracticeViewMode = "directory";
  const vp = typeof document !== "undefined" ? document.getElementById("mainViewport") : null;
  if (vp) vp.scrollTop = 0;
  renderDsaPage();
  syncUrlHash(false);
}
function stepDsaProblem(delta) {
  const problems = getDsaPracticeList();
  if (!problems.length) return;
  const idx = Math.max(0, problems.findIndex(x => x.number === selectedDsaNum));
  const nextIdx = Math.max(0, Math.min(problems.length - 1, idx + Number(delta || 0)));
  if (problems[nextIdx]) selectDsa(problems[nextIdx].number);
}
function loadDsaStarter() {
  const problems = getDsaPracticeList();
  const p = problems.find(x => x.number === selectedDsaNum);
  const starter = p && p.starterCodeByLanguage && p.starterCodeByLanguage[dsaLang];
  const box = document.getElementById("dsaCodeBox");
  if (box && starter !== undefined) box.value = starter;
}
function resetDsaCode() {
  loadDsaStarter();
  const problems = getDsaPracticeList();
  const p = problems.find(x => x.number === selectedDsaNum);
  const stdinBox = document.getElementById("dsaStdinBox");
  if (stdinBox && p) stdinBox.value = p.sampleInput || "";
  const outBox = document.getElementById("dsaOutputBox");
  if (outBox) outBox.style.display = "none";
  const trBox = document.getElementById("dsaTestResultsBox");
  if (trBox) trBox.innerHTML = "";
}
function loadDsaSolution() {
  const problems = getDsaPracticeList();
  const p = problems.find(x => x.number === selectedDsaNum);
  const sol = p && p.solutionCodeByLanguage && p.solutionCodeByLanguage[dsaLang];
  if (sol) document.getElementById("dsaCodeBox").value = sol;
}

// ============================================================================
// Multi-Language Code Runner (13 Languages via PBrainCompiler)
// ============================================================================
let compilerLang = "java", compilerPresetIdx = 0;

function openCompilerWithCode(lang, code, stdin = "") {
  compilerLang = COMPILER_TEMPLATES[lang] ? lang : "java";
  const tpl = COMPILER_TEMPLATES[compilerLang] || COMPILER_TEMPLATES.java;
  const trimmed = String(code || "").trim();
  const matchIdx = tpl && Array.isArray(tpl.presets)
    ? tpl.presets.findIndex(pr => String(pr.code || "").trim() === trimmed)
    : -1;
  compilerPresetIdx = matchIdx >= 0 ? matchIdx : 0;

  navigateTo("compiler");
  renderCompilerControls();
  document.getElementById("compilerCodeEditor").value = code;
  document.getElementById("compilerStdinInput").value = stdin || "";
  updateCompilerHtmlPreview(compilerLang === "html" ? code : null);

  if (typeof PBrainVisuals !== "undefined") {
    PBrainVisuals.clearVisualHost(document.getElementById("compilerVisualHost"));
    const guideHost = document.getElementById("compilerPresetGuideCard");
    if (matchIdx >= 0) {
      PBrainVisuals.renderPresetGuideCard(guideHost, compilerLang, tpl.presets[matchIdx].name);
    } else if (guideHost) {
      guideHost.innerHTML = "";
      guideHost.style.display = "none";
    }
  }
}

function updateCompilerHtmlPreview(htmlCode) {
  const wrap = document.getElementById("compilerHtmlWrap");
  const frame = document.getElementById("compilerHtmlFrame");
  if (htmlCode !== null) { wrap.style.display = "block"; frame.srcdoc = htmlCode; }
  else { wrap.style.display = "none"; }
}

function renderCompilerControls() {
  const chipsHost = document.getElementById("compilerLangChips");
  if (chipsHost) {
    chipsHost.innerHTML = PBrainCompiler.LANGUAGES.map(l =>
      `<button class="chip ${compilerLang === l.id ? "active" : ""}" onclick="selectCompilerLang('${l.id}')" type="button">${escapeHtml(l.name || l.label || l.id)}</button>`
    ).join("");
  }
  const tpl = COMPILER_TEMPLATES[compilerLang] || COMPILER_TEMPLATES.java;
  document.getElementById("compilerTemplateChips").innerHTML = tpl.presets.map((pr, i) =>
    `<button class="chip ${i === compilerPresetIdx ? "active" : ""}" onclick="loadCompilerPreset(${i})" type="button">${escapeHtml(pr.name)}</button>`
  ).join("");

  const nodeWrap = document.getElementById("compilerNodeToggleBtn");
  if (nodeWrap) {
    nodeWrap.style.display = compilerLang === "javascript" ? "inline-flex" : "none";
    const cfg = PBrainCompiler.getConfig();
    nodeWrap.className = cfg.forceRemoteJs ? "chip active" : "chip";
    nodeWrap.textContent = cfg.forceRemoteJs ? "JS Runtime: Node.js API" : "JS Runtime: Browser Worker";
  }
}

function selectCompilerLang(langId) {
  compilerLang = langId;
  compilerPresetIdx = 0;
  loadCompilerPreset(0);
  syncUrlHash(false);
}

function loadCompilerPreset(idx) {
  compilerPresetIdx = idx;
  const tpl = COMPILER_TEMPLATES[compilerLang] || COMPILER_TEMPLATES.java;
  const preset = tpl.presets[idx] || tpl.presets[0];
  const code = preset.code;
  document.getElementById("compilerCodeEditor").value = code;
  renderCompilerControls();
  updateCompilerHtmlPreview(compilerLang === "html" ? code : null);
  if (typeof PBrainVisuals !== "undefined") {
    PBrainVisuals.clearVisualHost(document.getElementById("compilerVisualHost"));
    PBrainVisuals.renderPresetGuideCard(
      document.getElementById("compilerPresetGuideCard"),
      compilerLang,
      preset.name
    );
  }
}

async function runCompilerCode() {
  const btn = document.getElementById("compilerRunBtn");
  const out = document.getElementById("compilerOutputText");
  const visualHost = document.getElementById("compilerVisualHost");
  const code = document.getElementById("compilerCodeEditor").value;
  const stdin = document.getElementById("compilerStdinInput").value;
  if (btn) { btn.disabled = true; btn.textContent = "Running..."; }
  out.textContent = `Running ${compilerLang.toUpperCase()}...`;
  if (typeof PBrainVisuals !== "undefined") PBrainVisuals.clearVisualHost(visualHost);

  const res = await PBrainCompiler.execute(compilerLang, code, stdin);
  if (res.isHtmlPreview) {
    updateCompilerHtmlPreview(res.htmlContent);
  } else {
    updateCompilerHtmlPreview(null);
    if (typeof PBrainVisuals !== "undefined") {
      PBrainVisuals.renderExecutionVisuals(visualHost, res);
    }
  }

  out.textContent = PBrainCompiler.formatResult(res);
  if (btn) { btn.disabled = false; btn.textContent = "▶ Compile & Run"; }
  if (res.success) recordActivity(`Ran ${(COMPILER_TEMPLATES[compilerLang] || {}).label || compilerLang} program`);
}

// ============================================================================
// Java Algorithms Visual Lab (All 5 Graphs + Direct SVG + PNG Modal)
// ============================================================================
const algoState = {};
ALGORITHMS.forEach(a => { algoState[a.id] = { stepIndex: 0, timer: null, hasRun: false, lang: "java", showCode: true }; });

function computeEdgeGeometry(u, v, width, height, radius, isDirected) {
  const ux = (u.xPct / 100) * width, uy = (u.yPct / 100) * height;
  const vx = (v.xPct / 100) * width, vy = (v.yPct / 100) * height;
  const dx = vx - ux, dy = vy - uy, len = Math.max(1, Math.hypot(dx, dy));
  const nx = dx / len, ny = dy / len, sp = radius + 2, ep = isDirected ? radius + 6 : radius + 2;
  return { x1: Math.round(ux + nx * sp), y1: Math.round(uy + ny * sp), x2: Math.round(vx - nx * ep), y2: Math.round(vy - ny * ep), labelX: Math.round((ux + vx) / 2 - ny * 10), labelY: Math.round((uy + vy) / 2 + nx * 10) };
}

function buildInlineSvg(algo) {
  const w = 640, h = 340, r = 24, map = {};
  algo.nodes.forEach(n => { map[n.id] = n; });
  const edges = algo.edges.map(e => {
    const c = computeEdgeGeometry(map[e.from], map[e.to], w, h, r, e.isDirected);
    const marker = e.isDirected ? ` marker-end="url(#arrow-default-${algo.id})"` : "";
    return `<g class="edge-group edge-default" id="edge-group-${e.id}"><line id="edge-line-${e.id}" x1="${c.x1}" y1="${c.y1}" x2="${c.x2}" y2="${c.y2}"${marker} /><rect class="weight-pill" x="${c.labelX - 15}" y="${c.labelY - 11}" width="30" height="22" rx="7" /><text class="weight-text" x="${c.labelX}" y="${c.labelY + 4}">${e.weight}</text></g>`;
  }).join("");
  const nodes = algo.nodes.map(n => {
    const cx = Math.round((n.xPct / 100) * w), cy = Math.round((n.yPct / 100) * h);
    const by = n.yPct < 30 ? cy + 40 : cy - 34;
    return `<g class="node-group node-default" id="node-group-${algo.id}-${n.id}"><circle class="node-halo" cx="${cx}" cy="${cy}" r="30" /><circle class="node-circle" cx="${cx}" cy="${cy}" r="${r}" /><text class="node-label" x="${cx}" y="${cy + 5}">${escapeHtml(n.label)}</text><g id="node-badge-${algo.id}-${n.id}" opacity="0"><rect class="badge-pill" x="${cx - 22}" y="${by - 11}" width="44" height="19" rx="6" /><text class="badge-text" id="node-badge-text-${algo.id}-${n.id}" x="${cx}" y="${by + 2}"></text></g></g>`;
  }).join("");
  return `<svg class="graph-svg" viewBox="0 0 ${w} ${h}" preserveAspectRatio="xMidYMid meet" role="img" aria-label="${escapeHtml(algo.title)} Graph"><defs><pattern id="dotGrid-${algo.id}" width="24" height="24" patternUnits="userSpaceOnUse"><circle cx="2" cy="2" r="1.1" fill="#E2E8F0" /></pattern><marker id="arrow-default-${algo.id}" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse"><path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="#94A3B8" /></marker><marker id="arrow-selected-${algo.id}" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse"><path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="#059669" /></marker><marker id="arrow-candidate-${algo.id}" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse"><path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="#D97706" /></marker><marker id="arrow-rejected-${algo.id}" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse"><path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="#E11D48" /></marker></defs><rect x="0" y="0" width="${w}" height="${h}" fill="#FFFFFF" /><rect x="0" y="0" width="${w}" height="${h}" fill="url(#dotGrid-${algo.id})" />${edges}${nodes}</svg>`;
}

function applyStepToAlgoCard(algoId) {
  const algo = ALGORITHMS.find(a => a.id === algoId), st = algoState[algoId];
  st.stepIndex = Math.max(0, Math.min(st.stepIndex, algo.steps.length - 1));
  const step = algo.steps[st.stepIndex];
  algo.edges.forEach(e => {
    const grp = document.getElementById(`edge-group-${e.id}`), line = document.getElementById(`edge-line-${e.id}`);
    if (!grp || !line) return;
    let cls = "edge-default", marker = `arrow-default-${algo.id}`;
    if (step.candidate === e.id) { cls = "edge-candidate"; marker = `arrow-candidate-${algo.id}`; }
    else if (step.selected.includes(e.id)) { cls = "edge-selected"; marker = `arrow-selected-${algo.id}`; }
    else if (step.rejected.includes(e.id)) { cls = "edge-rejected"; marker = `arrow-rejected-${algo.id}`; }
    grp.setAttribute("class", `edge-group ${cls}`);
    if (e.isDirected) line.setAttribute("marker-end", `url(#${marker})`);
  });
  algo.nodes.forEach(n => {
    const grp = document.getElementById(`node-group-${algo.id}-${n.id}`);
    if (grp) grp.setAttribute("class", `node-group ${step.active.includes(n.id) ? "node-active" : step.visited.includes(n.id) ? "node-visited" : "node-default"}`);
    const bg = document.getElementById(`node-badge-${algo.id}-${n.id}`), bt = document.getElementById(`node-badge-text-${algo.id}-${n.id}`);
    if (bg && bt) { const v = (step.badges && step.badges[n.id]) || ""; bt.textContent = v; bg.setAttribute("opacity", v ? "1" : "0"); }
  });
  document.getElementById(`step-title-${algoId}`).textContent = `Step ${st.stepIndex + 1}/${algo.steps.length}: ${step.title}`;
  document.getElementById(`step-desc-${algoId}`).textContent = step.description;
  const isComplete = st.stepIndex === algo.steps.length - 1;
  document.getElementById(`step-status-${algoId}`).textContent = isComplete ? "Complete" : "Trace";
  document.getElementById(`step-status-${algoId}`).className = isComplete ? "diff-badge done" : "diff-badge";
  document.getElementById(`progress-${algoId}`).style.width = `${algo.steps.length <= 1 ? 100 : (st.stepIndex / (algo.steps.length - 1)) * 100}%`;
  document.getElementById(`prev-btn-${algoId}`).disabled = st.stepIndex === 0;
  document.getElementById(`next-btn-${algoId}`).disabled = isComplete;
  document.getElementById(`play-btn-${algoId}`).textContent = st.timer ? "Pause" : "Play";
}

function stopAlgoPlayback(id) { if (algoState[id].timer) { clearInterval(algoState[id].timer); algoState[id].timer = null; } }
function startAlgoPlayback(id) {
  const algo = ALGORITHMS.find(a => a.id === id), st = algoState[id];
  stopAlgoPlayback(id);
  if (st.stepIndex >= algo.steps.length - 1) { st.stepIndex = 0; applyStepToAlgoCard(id); }
  st.timer = setInterval(() => {
    if (st.stepIndex < algo.steps.length - 1) { st.stepIndex++; applyStepToAlgoCard(id); }
    else { stopAlgoPlayback(id); applyStepToAlgoCard(id); }
  }, 650);
  applyStepToAlgoCard(id);
}

function runAlgoVisual(id) {
  const algo = ALGORITHMS.find(a => a.id === id), st = algoState[id];
  st.hasRun = true; st.stepIndex = 0;
  document.getElementById(`output-wrap-${id}`).style.display = "block";
  document.getElementById(`output-text-${id}`).textContent = st.lang === "java" ? algo.expectedJavaStdout : algo.expectedPythonStdout;
  if (!appState.ranAlgoIds.includes(id)) appState.ranAlgoIds.push(id);
  recordActivity(`Executed Graph Visual Lab: ${algo.title}`);
  if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordTrackRunSkill) {
    PBrainProfile.recordTrackRunSkill("dsa", `Graph Lab: ${algo.title} (${st.lang.toUpperCase()})`);
  }
  startAlgoPlayback(id);
}

function resetAlgoVisual(id) { stopAlgoPlayback(id); algoState[id].hasRun = false; algoState[id].stepIndex = 0; document.getElementById(`output-wrap-${id}`).style.display = "none"; applyStepToAlgoCard(id); }
function setAlgoLang(id, lang) {
  const algo = ALGORITHMS.find(a => a.id === id); algoState[id].lang = lang;
  document.getElementById(`tab-java-${id}`).classList.toggle("active", lang === "java");
  document.getElementById(`tab-python-${id}`).classList.toggle("active", lang === "python");
  document.getElementById(`run-btn-${id}`).textContent = lang === "java" ? "▶ Run Java" : "▶ Run Python";
  document.getElementById(`code-pre-${id}`).textContent = lang === "java" ? algo.javaCode : algo.pythonCode;
  if (algoState[id].hasRun) document.getElementById(`output-text-${id}`).textContent = lang === "java" ? algo.expectedJavaStdout : algo.expectedPythonStdout;
}

function exportAlgoPng(id) {
  const algo = ALGORITHMS.find(a => a.id === id), st = algoState[id];
  stopAlgoPlayback(id); applyStepToAlgoCard(id);
  const step = algo.steps[st.stepIndex], canvas = document.createElement("canvas");
  canvas.width = 1280; canvas.height = 980;
  const ctx = canvas.getContext("2d");
  ctx.fillStyle = "#FFFFFF"; ctx.fillRect(0, 0, 1280, 980);
  ctx.fillStyle = algo.accentColor; ctx.fillRect(0, 0, 1280, 96);
  ctx.fillStyle = "#FFFFFF"; ctx.font = "bold 32px sans-serif"; ctx.fillText(`${algo.orderNumber}. ${algo.title}`, 36, 46);
  ctx.font = "600 18px sans-serif"; ctx.fillText(`Step ${st.stepIndex + 1}/${algo.steps.length}: ${step.title}`, 36, 78);
  const gx0 = 60, gy0 = 130, gw = 1160, gh = 600, r = 38, nodeMap = {};
  algo.nodes.forEach(n => { nodeMap[n.id] = { ...n, cx: gx0 + (n.xPct / 100) * gw, cy: gy0 + (n.yPct / 100) * gh }; });
  algo.edges.forEach(edge => {
    const u = nodeMap[edge.from], v = nodeMap[edge.to], dx = v.cx - u.cx, dy = v.cy - u.cy, len = Math.max(1, Math.hypot(dx, dy));
    const nx = dx / len, ny = dy / len, sx = u.cx + nx * (r + 3), sy = u.cy + ny * (r + 3), ex = v.cx - nx * (edge.isDirected ? r + 8 : r + 3), ey = v.cy - ny * (edge.isDirected ? r + 8 : r + 3);
    let color = "#94A3B8", width = 4, dashed = false;
    if (step.candidate === edge.id) { color = "#D97706"; width = 8; } else if (step.selected.includes(edge.id)) { color = "#059669"; width = 7; } else if (step.rejected.includes(edge.id)) { color = "#E11D48"; width = 4; dashed = true; }
    ctx.save(); ctx.strokeStyle = color; ctx.lineWidth = width; ctx.lineCap = "round"; if (dashed) ctx.setLineDash([12, 8]);
    ctx.beginPath(); ctx.moveTo(sx, sy); ctx.lineTo(ex, ey); ctx.stroke(); ctx.restore();
    if (edge.isDirected) { const ang = Math.atan2(ey - sy, ex - sx); ctx.fillStyle = color; ctx.beginPath(); ctx.moveTo(ex, ey); ctx.lineTo(ex - 16 * Math.cos(ang - 0.42), ey - 16 * Math.sin(ang - 0.42)); ctx.lineTo(ex - 16 * Math.cos(ang + 0.42), ey - 16 * Math.sin(ang + 0.42)); ctx.closePath(); ctx.fill(); }
    const lx = (u.cx + v.cx) / 2 - ny * 16, ly = (u.cy + v.cy) / 2 + nx * 16;
    ctx.fillStyle = "#FFFFFF"; ctx.strokeStyle = color; ctx.lineWidth = 2; ctx.beginPath(); ctx.roundRect(lx - 22, ly - 16, 44, 32, 8); ctx.fill(); ctx.stroke();
    ctx.fillStyle = "#0F172A"; ctx.font = "bold 18px sans-serif"; ctx.textAlign = "center"; ctx.textBaseline = "middle"; ctx.fillText(String(edge.weight), lx, ly);
  });
  algo.nodes.forEach(n => {
    const pt = nodeMap[n.id], a = step.active.includes(n.id), vis = step.visited.includes(n.id);
    ctx.fillStyle = a ? "#DBEAFE" : vis ? "#ECFDF5" : "#FFFFFF"; ctx.strokeStyle = a ? "#2563EB" : vis ? "#059669" : "#475569";
    ctx.lineWidth = 4; ctx.beginPath(); ctx.arc(pt.cx, pt.cy, r, 0, Math.PI * 2); ctx.fill(); ctx.stroke();
    ctx.fillStyle = "#0F172A"; ctx.font = "bold 24px sans-serif"; ctx.textAlign = "center"; ctx.textBaseline = "middle"; ctx.fillText(n.label, pt.cx, pt.cy);
  });
  ctx.fillStyle = "#ECFDF5"; ctx.strokeStyle = "#86EFAC"; ctx.lineWidth = 2; ctx.beginPath(); ctx.roundRect(36, 765, 1208, 175, 14); ctx.fill(); ctx.stroke();
  ctx.textAlign = "left"; ctx.textBaseline = "top"; ctx.fillStyle = "#065F46"; ctx.font = "bold 22px sans-serif"; ctx.fillText(algo.finalResultTitle, 58, 788);
  ctx.fillStyle = "#047857"; ctx.font = "600 18px sans-serif"; ctx.fillText(algo.finalResultSummary, 58, 826);
  const url = canvas.toDataURL("image/png");
  document.getElementById("exportPreviewImg").src = url;
  document.getElementById("exportModalTitle").textContent = `${algo.title} — Snapshot Preview`;
  document.getElementById("downloadPngBtn").onclick = () => { const l = document.createElement("a"); l.download = `${algo.id}_step_${st.stepIndex + 1}.png`; l.href = url; l.click(); };
  document.getElementById("exportModal").classList.add("open");
}

function renderAlgoVisualLab() {
  document.getElementById("algoQuickJump").innerHTML = ALGORITHMS.map(a => `<a class="chip" href="#card-${a.id}" style="text-decoration:none;">${a.orderNumber}. ${escapeHtml(a.title)}</a>`).join("");
  document.getElementById("algoCardsGrid").innerHTML = ALGORITHMS.map(algo => `
    <article class="card" id="card-${algo.id}">
      <div style="display:flex;align-items:center;gap:10px;"><div class="sq-icon-badge" style="background:${algo.accentColor};color:#fff;width:32px;height:32px;border-radius:999px;font-weight:900;">${algo.orderNumber}</div>
      <div><div class="section-title">${escapeHtml(algo.title)}</div><div class="section-sub">${escapeHtml(algo.subtitle)}</div></div></div>
      <div style="display:flex;gap:8px;flex-wrap:wrap;"><button class="btn btn-primary" id="run-btn-${algo.id}" type="button" style="flex:1;background:${algo.accentColor};">▶ Run Java</button><button class="btn btn-outline" id="reset-btn-${algo.id}" type="button">↻ Reset</button><button class="btn btn-outline" id="export-btn-${algo.id}" type="button" style="color:${algo.accentColor};">Export PNG</button></div>
      <div class="chip-row"><span class="diff-badge">${escapeHtml(algo.sampleGraphSummary)}</span><span class="diff-badge" style="background:#eff6ff;color:#1d4ed8;">Time: ${escapeHtml(algo.complexity)}</span></div>
      <div class="sample-box"><div style="font-size:0.74rem;font-weight:700;margin-bottom:3px;">Sample Graph Input:</div><pre>${escapeHtml(algo.sampleGraphInput)}</pre></div>
      <div class="explain-box"><span aria-hidden="true">💡</span><span>${escapeHtml(algo.studentExplanation)}</span></div>
      <div class="graph-frame">${buildInlineSvg(algo)}<div class="graph-legend"><span class="legend-item"><span class="legend-dot"></span>Active</span><span class="legend-item"><span class="legend-bar" style="background:#059669;"></span>Selected</span><span class="legend-item"><span class="legend-bar" style="background:#D97706;"></span>Current</span><span class="legend-item"><span class="legend-dash"></span>Skipped</span></div></div>
      <div class="sample-box" style="display:flex;flex-direction:column;gap:8px;"><div class="section-head"><span style="font-size:0.82rem;font-weight:700;" id="step-title-${algo.id}"></span><span class="diff-badge" id="step-status-${algo.id}">Trace</span></div><div class="progress-track"><div class="progress-fill" id="progress-${algo.id}" style="background:${algo.accentColor};width:0%;"></div></div><p class="section-sub" id="step-desc-${algo.id}"></p><div style="display:flex;gap:6px;"><button class="btn btn-outline" style="flex:1;min-height:36px;" id="prev-btn-${algo.id}" type="button">Prev</button><button class="btn btn-outline" style="flex:1;min-height:36px;" id="play-btn-${algo.id}" type="button">Play</button><button class="btn btn-outline" style="flex:1;min-height:36px;" id="next-btn-${algo.id}" type="button">Next</button></div></div>
      <div class="result-box"><div style="font-weight:800;">✓ ${escapeHtml(algo.finalResultTitle)}</div><div>${escapeHtml(algo.finalResultSummary)}</div></div>
      <div class="output-box" id="output-wrap-${algo.id}" style="display:none;"><div class="output-label">Program Output</div><div id="output-text-${algo.id}"></div></div>
      <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;"><div class="chip-row"><button class="chip active" id="tab-java-${algo.id}" type="button">Java</button><button class="chip" id="tab-python-${algo.id}" type="button">Python</button></div><button class="top-pill-btn" id="toggle-code-btn-${algo.id}" type="button">Hide Code</button></div>
      <pre class="code-pre" id="code-pre-${algo.id}">${escapeHtml(algo.javaCode)}</pre>
    </article>`).join("");

  ALGORITHMS.forEach(a => {
    const id = a.id;
    document.getElementById(`run-btn-${id}`).addEventListener("click", () => runAlgoVisual(id));
    document.getElementById(`reset-btn-${id}`).addEventListener("click", () => resetAlgoVisual(id));
    document.getElementById(`export-btn-${id}`).addEventListener("click", () => exportAlgoPng(id));
    document.getElementById(`prev-btn-${id}`).addEventListener("click", () => { stopAlgoPlayback(id); algoState[id].stepIndex = Math.max(0, algoState[id].stepIndex - 1); applyStepToAlgoCard(id); });
    document.getElementById(`next-btn-${id}`).addEventListener("click", () => { stopAlgoPlayback(id); algoState[id].stepIndex = Math.min(a.steps.length - 1, algoState[id].stepIndex + 1); applyStepToAlgoCard(id); });
    document.getElementById(`play-btn-${id}`).addEventListener("click", () => { if (algoState[id].timer) { stopAlgoPlayback(id); applyStepToAlgoCard(id); } else startAlgoPlayback(id); });
    document.getElementById(`tab-java-${id}`).addEventListener("click", () => setAlgoLang(id, "java"));
    document.getElementById(`tab-python-${id}`).addEventListener("click", () => setAlgoLang(id, "python"));
    document.getElementById(`toggle-code-btn-${id}`).addEventListener("click", () => {
      algoState[id].showCode = !algoState[id].showCode;
      document.getElementById(`code-pre-${id}`).style.display = algoState[id].showCode ? "block" : "none";
      document.getElementById(`toggle-code-btn-${id}`).textContent = algoState[id].showCode ? "Hide Code" : "Show Code";
    });
    applyStepToAlgoCard(id);
  });
}

// ============================================================================
// Progress, Profile, Storage Metrics & Signed SHA-256 Backup/Restore
// ============================================================================
async function sha256Hex(text) {
  const buf = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(text));
  return Array.from(new Uint8Array(buf)).map(b => b.toString(16).padStart(2, "0")).join("");
}

function measureLocalStorageKb() {
  let bytes = 0;
  try {
    for (let i = 0; i < localStorage.length; i++) {
      const k = localStorage.key(i) || "";
      bytes += (k.length + (localStorage.getItem(k) || "").length) * 2;
    }
  } catch (_) {}
  return (bytes / 1024).toFixed(1);
}

function renderProgressAndProfile() {
  if (typeof PBrainProgress !== "undefined" && PBrainProgress.render) {
    PBrainProgress.render();
  }
  if (typeof PBrainProfile !== "undefined" && PBrainProfile.render) {
    PBrainProfile.render();
  }
}

// ============================================================================
// Wire Events & Boot Complete PBrain Web Companion
// ============================================================================
if (typeof window !== "undefined") {
  window.addEventListener("popstate", handlePopState);

  window.addEventListener("DOMContentLoaded", async () => {
    const splash = document.getElementById("startingSplash");
    if (splash) {
      const dismissSplash = () => splash.classList.add("hidden");
      splash.addEventListener("click", dismissSplash);
      splash.addEventListener("keydown", e => { if (e.key === "Enter" || e.key === " ") dismissSplash(); });
      setTimeout(dismissSplash, 900);
    }

    document.querySelectorAll(".nav-btn, .rail-btn, .rail-brand").forEach(btn => {
      btn.addEventListener("click", () => {
        const tab = btn.dataset.tab || "home";
        switchBottomTab(tab);
      });
    });
    document.querySelectorAll("[data-nav]").forEach(el => {
      el.addEventListener("click", e => {
        e.stopPropagation();
        navigateTo(el.dataset.nav);
      });
    });
    document.getElementById("topBackBtn").addEventListener("click", () => {
      handleInAppBack();
    });

    document.getElementById("homeThemeBtn").addEventListener("click", () => {
      if (typeof PBrainProfile !== "undefined" && PBrainProfile.cycleThemeMode) {
        PBrainProfile.cycleThemeMode();
      } else {
        appState.darkMode = !appState.darkMode;
        saveAppState();
        document.body.classList.toggle("dark", !!appState.darkMode);
      }
    });

    const notifModal = document.getElementById("notificationsModal");
    document.getElementById("notificationsBtn").addEventListener("click", () => notifModal.classList.add("open"));
    document.getElementById("closeNotifBtn").addEventListener("click", () => notifModal.classList.remove("open"));
    document.getElementById("closeNotifFooterBtn").addEventListener("click", () => notifModal.classList.remove("open"));
    document.getElementById("notifDailyBtn").addEventListener("click", () => { notifModal.classList.remove("open"); openQuizSubject("dsa", "MEDIUM"); });
    notifModal.addEventListener("click", e => { if (e.target.id === "notificationsModal") notifModal.classList.remove("open"); });

    const loginForm = document.getElementById("loginForm");
    if (loginForm) {
      loginForm.addEventListener("submit", e => {
        e.preventDefault();
        submitLoginForm();
      });
    }
    const signupForm = document.getElementById("signupForm");
    if (signupForm) {
      signupForm.addEventListener("submit", e => {
        e.preventDefault();
        submitSignupForm();
      });
    }
    const forgotForm = document.getElementById("forgotPasswordForm");
    if (forgotForm) {
      forgotForm.addEventListener("submit", e => {
        e.preventDefault();
        submitForgotPasswordForm();
      });
    }

    const goAuth = (target, clearFn) => {
      if (typeof clearFn === "function") clearFn();
      if (target === "forgot-password") {
        const loginEmail = document.getElementById("loginEmailInput");
        const forgotEmail = document.getElementById("forgotEmailInput");
        if (loginEmail && forgotEmail && loginEmail.value.trim() && !forgotEmail.value.trim()) {
          forgotEmail.value = loginEmail.value.trim();
        }
      }
      navigateTo(target, true, { resetScroll: true });
    };
    const bindNav = (id, fn) => {
      const el = document.getElementById(id);
      if (el) el.addEventListener("click", fn);
    };
    bindNav("loginGoSignupBtn", () => goAuth("signup", () => { showSignupError(""); showSignupSuccess(""); }));
    bindNav("loginGoForgotBtn", () => goAuth("forgot-password", () => { showForgotError(""); showForgotSuccess(""); }));
    bindNav("signupGoLoginBtn", () => goAuth("login", () => { showLoginError(""); showLoginSuccess(""); }));
    bindNav("forgotGoLoginBtn", () => goAuth("login", () => { showLoginError(""); showLoginSuccess(""); }));
    bindNav("forgotGoSignupBtn", () => goAuth("signup", () => { showSignupError(""); showSignupSuccess(""); }));

    bindNav("loginGoogleBtn", () => handleGoogleAuth(showLoginError, "loginGoogleBtn", "loginSubmitBtn"));
    bindNav("signupGoogleBtn", () => handleGoogleAuth(showSignupError, "signupGoogleBtn", "signupSubmitBtn"));
    bindNav("loginGuestBtn", enterLocalWorkspace);

    // Delegated password visibility toggles across Auth screens & account modals
    document.addEventListener("click", e => {
      const btn = e.target && e.target.closest ? e.target.closest("[data-toggle-pw]") : null;
      if (!btn) return;
      const targetId = btn.getAttribute("data-toggle-pw");
      const inp = targetId ? document.getElementById(targetId) : null;
      if (!inp) return;
      const show = inp.type === "password";
      inp.type = show ? "text" : "password";
      btn.textContent = show ? "Hide" : "Show";
      btn.setAttribute("aria-pressed", String(show));
      btn.setAttribute("aria-label", show ? "Hide password" : "Show password");
    });

    // Live password strength meters (Sign Up & Change Password modal)
    const signupPwInp = document.getElementById("signupPasswordInput");
    if (signupPwInp) {
      signupPwInp.addEventListener("input", () => updatePasswordStrengthUI(signupPwInp, "signupStrengthBar", "signupStrengthText"));
    }
    const cpNewInp = document.getElementById("cpNewInput");
    if (cpNewInp) {
      cpNewInp.addEventListener("input", () => updatePasswordStrengthUI(cpNewInp, "cpStrengthBar", "cpStrengthText"));
    }

    document.getElementById("homeSearchInput").addEventListener("input", e => handleGlobalSearch(e.target.value));
    PBrainVoiceSearch.init();
    document.getElementById("closeReaderBtn").addEventListener("click", () => {
      activeTrackId = null;
      if (typeof PBrainCourseHub !== "undefined" && PBrainCourseHub.close) PBrainCourseHub.close();
      else document.getElementById("lessonReaderCard").style.display = "none";
    });

    // DSA 37 Runner & Test Suite
    document.getElementById("dsaRunBtn").addEventListener("click", async () => {
      const problems = cachedDsaPractice || (typeof PBrainDsaViz !== "undefined" && PBrainDsaViz.getDataset && PBrainDsaViz.getDataset()?.practice) || [];
      const p = problems.find(x => x.number === selectedDsaNum);
      const outBox = document.getElementById("dsaOutputBox");
      const outTxt = document.getElementById("dsaOutputText");
      const trBox = document.getElementById("dsaTestResultsBox");
      if (trBox) trBox.innerHTML = "";
      outBox.style.display = "block";
      outTxt.textContent = `Executing ${dsaLang} via PBrainCompiler...`;
      let dsaVisualHost = document.getElementById("dsaVisualHost");
      if (!dsaVisualHost) {
        dsaVisualHost = document.createElement("div");
        dsaVisualHost.id = "dsaVisualHost";
        dsaVisualHost.className = "visual-host";
        outBox.appendChild(dsaVisualHost);
      }
      if (typeof PBrainVisuals !== "undefined") PBrainVisuals.clearVisualHost(dsaVisualHost);

      const stdinEl = document.getElementById("dsaStdinBox");
      const customStdin = stdinEl ? stdinEl.value : (p ? (p.sampleInput || "") : "");
      const res = await PBrainCompiler.execute(mapDsaLangKey(dsaLang), document.getElementById("dsaCodeBox").value, customStdin);
      const matched = res.success && p && p.expectedOutput && res.stdout.trim() === p.expectedOutput.trim();
      outTxt.textContent = `${PBrainCompiler.formatResult(res)}${matched ? "\n\n✓ Sample Test Case Passed!" : ""}`;
      if (typeof PBrainVisuals !== "undefined" && !res.isHtmlPreview) {
        PBrainVisuals.renderExecutionVisuals(dsaVisualHost, res);
      }
      if (p) {
        recordActivity(`Ran DSA #${p.number}: ${p.title}`);
        if (matched && typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(`dsa_${p.number}`, p.title, mapDsaLangKey(dsaLang));
        }
      }
    });

    const dsaTestBtn = document.getElementById("dsaTestBtn");
    if (dsaTestBtn) {
      dsaTestBtn.addEventListener("click", async () => {
        const problems = cachedDsaPractice || (typeof PBrainDsaViz !== "undefined" && PBrainDsaViz.getDataset && PBrainDsaViz.getDataset()?.practice) || [];
        const p = problems.find(x => x.number === selectedDsaNum);
        const outBox = document.getElementById("dsaOutputBox");
        const outTxt = document.getElementById("dsaOutputText");
        const trBox = document.getElementById("dsaTestResultsBox");
        if (!p || !outBox || !outTxt) return;
        outBox.style.display = "block";
        outTxt.textContent = `Running automated test suite for #${p.number} (${dsaLang})...`;
        if (trBox) trBox.innerHTML = "";
        dsaTestBtn.disabled = true;
        try {
          const stdinEl = document.getElementById("dsaStdinBox");
          const code = document.getElementById("dsaCodeBox").value;
          const fallbackStdin = stdinEl ? stdinEl.value : (p.sampleInput || "");
          if (typeof PBrainPracticeEngine !== "undefined" && PBrainPracticeEngine.gradeTestCasesSequentially) {
            const graded = await PBrainPracticeEngine.gradeTestCasesSequentially(
              p,
              mapDsaLangKey(dsaLang),
              code,
              fallbackStdin,
              (idx, tot, msg) => { outTxt.textContent = msg; }
            );
            outTxt.textContent = graded.allPassed
              ? `✓ All ${graded.passedCount}/${graded.totalCount} test cases passed!`
              : `${graded.passedCount}/${graded.totalCount} test cases passed. Review details below.`;
            if (trBox) trBox.innerHTML = renderDsaTestResultsHtml(graded);
            if (graded.allPassed) {
              if (!appState.solvedDsaNumbers.includes(p.number)) appState.solvedDsaNumbers.push(p.number);
              if (typeof saveAppState === "function") saveAppState();
              recordActivity(`Passed DSA Tests #${p.number}: ${p.title}`);
              if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
                PBrainProfile.recordPracticeSolved(`dsa_${p.number}`, p.title, mapDsaLangKey(dsaLang));
              }
              const statusEl = document.getElementById("dsaDetailStatus");
              if (statusEl) { statusEl.textContent = "✓ Solved"; statusEl.className = "diff-badge done"; }
              const solvedBadge = document.getElementById("dsaSolvedCountBadge");
              if (solvedBadge) solvedBadge.textContent = `${appState.solvedDsaNumbers.length} / ${problems.length} Solved`;
              renderDsaPage();
            }
          }
        } finally {
          dsaTestBtn.disabled = false;
        }
      });
    }

    document.getElementById("dsaMarkSolvedBtn").addEventListener("click", () => {
      const problems = getDsaPracticeList();
      const p = problems.find(x => x.number === selectedDsaNum);
      if (p && !appState.solvedDsaNumbers.includes(p.number)) {
        appState.solvedDsaNumbers.push(p.number);
        if (typeof saveAppState === "function") saveAppState();
        recordActivity(`Solved DSA #${p.number}: ${p.title}`);
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(`dsa_${p.number}`, p.title, mapDsaLangKey(dsaLang));
        }
      }
      renderDsaPage();
    });

  // Code Runner & Compiler Settings
  document.getElementById("compilerRunBtn").addEventListener("click", runCompilerCode);
  document.getElementById("compilerCopyBtn").addEventListener("click", () => {
    if (navigator.clipboard) navigator.clipboard.writeText(document.getElementById("compilerCodeEditor").value);
    document.getElementById("compilerCopyBtn").textContent = "Copied!";
    setTimeout(() => { document.getElementById("compilerCopyBtn").textContent = "Copy Code"; }, 1200);
  });
  document.getElementById("compilerResetBtn").addEventListener("click", () => loadCompilerPreset(compilerPresetIdx));

  const nodeToggle = document.getElementById("compilerNodeToggleBtn");
  if (nodeToggle) {
    nodeToggle.addEventListener("click", () => {
      const cfg = PBrainCompiler.getConfig();
      PBrainCompiler.saveConfig({ ...cfg, forceRemoteJs: !cfg.forceRemoteJs });
      renderCompilerControls();
    });
  }
  const settingsBtn = document.getElementById("compilerSettingsToggleBtn");
  const settingsBox = document.getElementById("compilerSettingsPanel");
  if (settingsBtn && settingsBox) {
    settingsBtn.addEventListener("click", () => {
      const open = settingsBox.style.display === "none";
      settingsBox.style.display = open ? "flex" : "none";
      if (open) {
        const cfg = PBrainCompiler.getConfig();
        const judgeInp = document.getElementById("cfgJudgeUrl");
        if (judgeInp) judgeInp.value = cfg.judge0Url || "";
        const msgEl = document.getElementById("compilerSettingsMsg");
        if (msgEl) msgEl.textContent = "";
      }
    });
  }
  const saveCfgBtn = document.getElementById("cfgSaveCompilerBtn");
  if (saveCfgBtn) {
    saveCfgBtn.addEventListener("click", () => {
      const cfg = PBrainCompiler.getConfig();
      const judgeInp = document.getElementById("cfgJudgeUrl");
      const msgEl = document.getElementById("compilerSettingsMsg");
      const result = PBrainCompiler.saveConfig({
        ...cfg,
        judge0Url: judgeInp ? judgeInp.value.trim() : ""
      });
      if (result && result.ok === false) {
        if (msgEl) {
          msgEl.style.color = "var(--rose)";
          msgEl.textContent = result.error || "Rejected invalid compiler endpoint.";
        }
        return;
      }
      if (msgEl) {
        msgEl.style.color = "var(--emerald)";
        msgEl.textContent = "✓ Approved HTTPS compiler endpoint saved. Private API keys stay server-side.";
      }
    });
  }

  // Central telemetry hook for every program executed via PBrainCompiler
  if (typeof PBrainCompiler !== "undefined" && PBrainCompiler.onAfterExecute) {
    PBrainCompiler.onAfterExecute((lang, code, res) => {
      if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordCodeExecution) {
        PBrainProfile.recordCodeExecution(lang, code, res);
      }
    });
  }

  const closeModal = () => document.getElementById("exportModal").classList.remove("open");
  document.getElementById("closeModalBtn").addEventListener("click", closeModal);
  document.getElementById("closeModalFooterBtn").addEventListener("click", closeModal);
  document.getElementById("exportModal").addEventListener("click", e => { if (e.target.id === "exportModal") closeModal(); });

  // Initialize Profile state, theme engine (System/Light/Dark), and event bindings
  if (typeof PBrainProfile !== "undefined" && PBrainProfile.init) {
    PBrainProfile.init();
  }

  window.onPBrainAuthChanged = user => {
    if (typeof PBrainAiChat !== "undefined" && PBrainAiChat.onAuthChanged) {
      PBrainAiChat.onAuthChanged(user);
    }
    renderHomePage();
    renderLearnPage();
    renderProgressAndProfile();
    renderHomeStats();
    if (user && isAuthPage(appState.currentPage)) {
      showSessionExpiredBanner("");
      completeAuthNavigationToHome();
    } else if (!user && !isSessionAuthenticated() && !isAuthPage(appState.currentPage)) {
      sentinelInstalled = false;
      lastRootBackAt = 0;
      navigateTo("login", false);
    } else if (isAuthPage(appState.currentPage)) {
      renderAuthScreens();
    }
  };
  window.onPBrainSessionExpired = msg => {
    if (typeof PBrainAiChat !== "undefined" && PBrainAiChat.onAuthChanged) {
      PBrainAiChat.onAuthChanged(null);
    }
    sentinelInstalled = false;
    lastRootBackAt = 0;
    exitingAtRoot = false;
    hideBackExitToast();
    resetPasswordVisibilityForIds(["loginPasswordInput", "signupPasswordInput", "signupConfirmPasswordInput", "cpCurrentInput", "cpNewInput", "cpConfirmInput", "deleteAccountPasswordInput"]);
    showLoginSuccess("");
    showLoginError("");
    showSessionExpiredBanner(msg || "Your session has expired. Please sign in again to continue.");
    navigateTo("login", false);
  };
  window.onPBrainAuthError = msg => {
    if (appState.currentPage === "signup") showSignupError(msg);
    else if (appState.currentPage === "forgot-password") showForgotError(msg);
    else showLoginError(msg);
  };

  if (typeof PBrainAuth !== "undefined" && PBrainAuth.init) {
    await PBrainAuth.init();
  }

  if (COMPILER_TEMPLATES[appState.defaultLang]) compilerLang = appState.defaultLang;
  renderHomePage(); renderLearnPage(); loadCompilerPreset(0); renderAlgoVisualLab(); renderProgressAndProfile();
  if (!isSessionAuthenticated()) {
    sentinelInstalled = false;
    const rawHash = location.hash ? location.hash.replace(/^#\/?/, "").trim() : "";
    if (isRestorableSharedHash(rawHash)) {
      savePendingSharedHash(location.hash);
    }
    const bootAuthPage = isAuthPage(rawHash) ? rawHash : "login";
    navigateTo(bootAuthPage, false);
    if (typeof PBrainAuth !== "undefined" && PBrainAuth.getSessionExpiredNotice) {
      const notice = PBrainAuth.getSessionExpiredNotice();
      if (notice) showSessionExpiredBanner(notice);
    }
  } else if (location.hash && location.hash.length > 1) {
    const initialHash = location.hash;
    restoreFromUrlHash(initialHash, false);
    installHomeSentinelIfNeeded(appState.currentPage || "home", buildUrlHash());
  } else {
    const startPage = (PAGE_META[appState.currentPage] && !isAuthPage(appState.currentPage)) ? appState.currentPage : "home";
    navigateTo(startPage, false);
    installHomeSentinelIfNeeded(startPage, buildUrlHash());
  }
  });
}
