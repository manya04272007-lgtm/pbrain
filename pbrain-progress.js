// PBrain Learning Progress Screen Renderer — Parity with Android ProgressScreen.kt & LearningProgressViewModel.kt
const PBrainProgress = (() => {
  let loadedRoadmaps = null;
  let roadmapFetchStarted = false;

  const STATUS_LABELS = {
    SUCCESS: "Success",
    FAILED: "Failed",
    PRACTICED: "Practiced",
    COMPLETED: "Completed"
  };

  function getEscaped(str) {
    if (typeof escapeHtml === "function") return escapeHtml(str);
    return String(str == null ? "" : str)
      .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
  }

  function formatRelTime(ts) {
    if (typeof PBrainProfile !== "undefined" && PBrainProfile.formatRelativeTime) {
      return PBrainProfile.formatRelativeTime(ts);
    }
    if (!ts) return "Just now";
    const diffSec = Math.max(0, Math.floor((Date.now() - ts) / 1000));
    if (diffSec < 60) return "Just now";
    if (diffSec < 3600) return `${Math.floor(diffSec / 60)}m ago`;
    if (diffSec < 86400) return `${Math.floor(diffSec / 3600)}h ago`;
    return `${Math.floor(diffSec / 86400)}d ago`;
  }

  function getRoadmapsList() {
    if (!loadedRoadmaps && !roadmapFetchStarted && typeof PBrainDataLoader !== "undefined" && PBrainDataLoader.loadCareerInterview) {
      roadmapFetchStarted = true;
      PBrainDataLoader.loadCareerInterview().then(d => {
        if (d && Array.isArray(d.roadmaps) && d.roadmaps.length) {
          loadedRoadmaps = d.roadmaps;
          if (typeof appState !== "undefined" && appState.currentPage === "progress") {
            render();
          }
        }
      }).catch(() => {});
    }
    return loadedRoadmaps || (typeof CAREER_ROADMAPS !== "undefined" ? CAREER_ROADMAPS : []);
  }

  function computeSnapshot() {
    if (typeof PBrainProfile !== "undefined" && PBrainProfile.ensureStateShape) {
      PBrainProfile.ensureStateShape();
    }
    const state = typeof appState !== "undefined" ? appState : {};
    const tracks = typeof TRACKS !== "undefined" ? TRACKS : [];
    const telemetry = state.telemetry || {};
    const completedTrackIds = Array.isArray(state.completedTrackIds) ? state.completedTrackIds : [];
    const completedMilestones = Array.isArray(state.completedMilestones) ? state.completedMilestones : [];

    // 1. Saved Quiz Scores (exact per-target entities sorted newest first)
    const quizMap = state.quizScoresByKey && typeof state.quizScoresByKey === "object" ? state.quizScoresByKey : {};
    const quizScores = Object.values(quizMap)
      .filter(q => q && q.title)
      .sort((a, b) => (b.lastAttemptAtMillis || 0) - (a.lastAttemptAtMillis || 0));

    const quizScoresByCourseId = {};
    const quizScoresByRoadmapId = {};
    quizScores.forEach(q => {
      if (q.targetType === "COURSE" && q.targetId) {
        quizScoresByCourseId[q.targetId] = q;
      }
      if (q.roadmapPathId) {
        const existing = quizScoresByRoadmapId[q.roadmapPathId];
        if (!existing || (q.bestScorePercent || 0) >= (existing.bestScorePercent || 0)) {
          quizScoresByRoadmapId[q.roadmapPathId] = q;
        }
      }
    });

    // 2. Topics & Mastery Tier (matches MasteryProgressCalculator + ProgressScreen.kt)
    const totalTopics = Math.max(tracks.length, 1);
    const completedCount = completedTrackIds.length;
    const topicsFraction = Math.max(0, Math.min(1, completedCount / totalTopics));
    const topicsPercent = Math.round(topicsFraction * 100);

    const quizzesCompletedCount = quizScores.length;
    const avgQuizFromSaved = quizzesCompletedCount > 0
      ? Math.round(quizScores.reduce((sum, q) => sum + Math.max(0, Math.min(100, Number(q.bestScorePercent) || 0)), 0) / quizzesCompletedCount)
      : 0;
    const avgQuizFromTelemetry = (telemetry.quizAttemptsCount || 0) > 0
      ? Math.max(0, Math.min(100, Math.round((telemetry.quizScoreSumPercent || 0) / telemetry.quizAttemptsCount)))
      : 0;
    const displayedQuizAverage = quizzesCompletedCount > 0 ? avgQuizFromSaved : avgQuizFromTelemetry;

    const lessonCompletionPercent = Math.max(0, Math.min(100, Math.round((completedCount / Math.max(10, tracks.length, completedCount)) * 100)));
    const overallMasteryPercent = Math.max(0, Math.min(100, Math.round(lessonCompletionPercent * 0.50 + displayedQuizAverage * 0.50)));
    const masteryTierLabel = overallMasteryPercent >= 90 ? "Master"
      : overallMasteryPercent >= 70 ? "Proficient"
      : overallMasteryPercent >= 40 ? "Builder"
      : overallMasteryPercent >= 15 ? "Apprentice"
      : "Explorer";

    // 3. Learning Paths Progress
    const roadmaps = getRoadmapsList();
    const pathProgressList = roadmaps.map(path => {
      const milestones = (path.stages || []).flatMap(s => s.milestones || []);
      const totalMilestones = milestones.length;
      const doneMilestones = milestones.filter(m => completedMilestones.includes(m.id)).length;
      const frac = totalMilestones > 0 ? Math.max(0, Math.min(1, doneMilestones / totalMilestones)) : 0;
      const pct = Math.round(frac * 100);
      const linkedQuiz = quizScoresByRoadmapId[path.id] || quizScores.find(q => q.targetType === "ROADMAP" && q.targetId === path.id) || null;
      return {
        pathId: path.id,
        title: path.title,
        badge: path.badge || "Track",
        estimatedWeeks: path.estimatedWeeks || "Self-paced",
        accentColor: path.accentColorHex || path.accent || "#2563EB",
        completedMilestones: doneMilestones,
        totalMilestones,
        progressFraction: frac,
        progressPercent: pct,
        bestQuizScorePercent: linkedQuiz ? linkedQuiz.bestScorePercent : null,
        quizAttemptsCount: linkedQuiz ? linkedQuiz.attemptsCount : 0
      };
    });

    const totalMilestonesAllPaths = pathProgressList.reduce((s, p) => s + p.totalMilestones, 0);
    const completedMilestonesAllPaths = pathProgressList.reduce((s, p) => s + p.completedMilestones, 0);
    const overallRoadmapPercent = totalMilestonesAllPaths > 0
      ? Math.max(0, Math.min(100, Math.round((completedMilestonesAllPaths / totalMilestonesAllPaths) * 100)))
      : 0;
    const roadmapFraction = overallRoadmapPercent / 100;

    // 4. Language Skills, Badges, Streak & Compiler Pass Rate (exact live numbers, zero fake preview)
    const totalRuns = Number(telemetry.totalProgramsExecuted) || 0;
    const successfulPrograms = Number(telemetry.successfulPrograms) || 0;
    const passRateFraction = totalRuns > 0 ? Math.max(0, Math.min(1, successfulPrograms / totalRuns)) : 0;
    const passRatePercent = Math.round(passRateFraction * 100);

    const streakDays = (typeof PBrainProfile !== "undefined" && PBrainProfile.computeStreakDays)
      ? PBrainProfile.computeStreakDays(telemetry.activeDatesIso || [])
      : (Array.isArray(telemetry.activeDatesIso) ? telemetry.activeDatesIso.length : 0);

    const languageSkills = (typeof PBrainProfile !== "undefined" && PBrainProfile.computeLanguageSkills)
      ? PBrainProfile.computeLanguageSkills()
      : [];

    const badges = (typeof PBrainProfile !== "undefined" && PBrainProfile.computeAchievements)
      ? PBrainProfile.computeAchievements(languageSkills)
      : [];

    // 5. Recent Activity History
    const recentActivity = Array.isArray(telemetry.recentActivity) ? telemetry.recentActivity : [];

    return {
      tracks,
      completedTrackIds,
      totalTopics,
      completedCount,
      topicsFraction,
      topicsPercent,
      displayedQuizAverage,
      overallMasteryPercent,
      masteryTierLabel,
      streakDays,
      totalRuns,
      successfulPrograms,
      passRateFraction,
      passRatePercent,
      pathProgressList,
      totalMilestonesAllPaths,
      completedMilestonesAllPaths,
      overallRoadmapPercent,
      roadmapFraction,
      quizScores,
      quizScoresByCourseId,
      languageSkills,
      badges,
      recentActivity
    };
  }

  function renderConcentricSvg(topicsFraction, roadmapFraction, passRateFraction, topicsPercent) {
    const r1 = 45, c1 = 2 * Math.PI * r1;
    const r2 = 33, c2 = 2 * Math.PI * r2;
    const r3 = 22.5, c3 = 2 * Math.PI * r3;
    const d1 = (Math.max(0, Math.min(1, topicsFraction)) * c1).toFixed(2);
    const d2 = (Math.max(0, Math.min(1, roadmapFraction)) * c2).toFixed(2);
    const d3 = (Math.max(0, Math.min(1, passRateFraction)) * c3).toFixed(2);

    return `
      <div class="progress-ring-box" role="img" aria-label="Completion chart: Topics ${topicsPercent} percent">
        <svg viewBox="0 0 104 104" width="104" height="104" class="progress-ring-svg">
          <g transform="rotate(-90 52 52)">
            <circle class="ring-track" cx="52" cy="52" r="${r1}" stroke-width="9.5" />
            <circle class="ring-arc ring-primary" cx="52" cy="52" r="${r1}" stroke-width="9.5"
              stroke-dasharray="${d1} ${c1.toFixed(2)}" />

            <circle class="ring-track" cx="52" cy="52" r="${r2}" stroke-width="7.8" />
            <circle class="ring-arc ring-secondary" cx="52" cy="52" r="${r2}" stroke-width="7.8"
              stroke-dasharray="${d2} ${c2.toFixed(2)}" />

            <circle class="ring-track" cx="52" cy="52" r="${r3}" stroke-width="6.8" />
            <circle class="ring-arc ring-success" cx="52" cy="52" r="${r3}" stroke-width="6.8"
              stroke-dasharray="${d3} ${c3.toFixed(2)}" />
          </g>
        </svg>
        <div class="progress-ring-center" id="progressRingCenterPct">${topicsPercent}%</div>
      </div>`;
  }

  function renderLanguageActivitySection(snap) {
    const activeLangs = snap.languageSkills
      .filter(s => s.runsCount > 0)
      .sort((a, b) => b.runsCount - a.runsCount);
    const totalActivityRuns = activeLangs.reduce((sum, s) => sum + s.runsCount, 0);

    if (snap.totalRuns === 0 && totalActivityRuns === 0) {
      return `
        <div class="progress-muted-callout">
          Run programs in Practice or Playground to plot your per-language execution bar chart.
        </div>`;
    }

    const topFive = activeLangs.slice(0, 5);
    const remaining = activeLangs.slice(5);
    const maxRuns = Math.max(1, topFive[0] ? topFive[0].runsCount : 1);
    const displayTotal = Math.max(snap.totalRuns, totalActivityRuns);

    const barsHtml = topFive.map(stat => {
      const pct = Math.max(4, Math.round((stat.runsCount / maxRuns) * 100));
      return `
        <div class="progress-lang-row">
          <span class="progress-lang-name" title="${getEscaped(stat.name)}">${getEscaped(stat.name)}</span>
          <div class="progress-lang-track">
            <div class="progress-lang-fill" style="width:${pct}%;"></div>
          </div>
          <span class="progress-lang-count">${stat.runsCount}</span>
        </div>`;
    }).join("");

    const extraChips = remaining.length
      ? `<div class="chip-row" style="margin-top:4px;">${remaining.map(s =>
          `<span class="diff-badge">${getEscaped(s.name)}: ${s.runsCount}</span>`
        ).join("")}</div>`
      : "";

    return `
      <div class="progress-lang-chart-wrap">
        <div class="progress-lang-chart-title">Runs by Language (${displayTotal} total)</div>
        ${barsHtml}
        ${extraChips}
      </div>`;
  }

  function render() {
    const root = document.getElementById("progressScreenContent");
    if (!root) return;

    const snap = computeSnapshot();
    const unlockedCount = snap.badges.filter(b => b.unlocked).length;

    // TopBar sync when viewing Progress page
    if (typeof appState !== "undefined" && appState.currentPage === "progress") {
      const topTitle = document.getElementById("topBarTitle");
      const topSub = document.getElementById("topBarSubtitle");
      if (topTitle) topTitle.textContent = "Your Progress";
      if (topSub) topSub.textContent = "Mastery, Analytics, Badges & Coding History";
    }

    // 1. Hero Mastery Card
    const heroHtml = `
      <section class="progress-hero-card" id="progressHeroMasteryCard" aria-label="Overall Curriculum Mastery">
        <div class="progress-hero-kicker" id="progressMasteryKicker">
          Overall Curriculum Mastery • ${getEscaped(snap.masteryTierLabel)} (${snap.overallMasteryPercent}%)
        </div>
        <div class="progress-hero-headline" id="progressTopicsHeadline">
          ${snap.completedCount} of ${snap.totalTopics} Topics Completed
        </div>
        <div class="progress-hero-sub" id="progressRoadmapSubline">
          Learning Roadmaps: ${snap.overallRoadmapPercent}% (${snap.completedMilestonesAllPaths}/${snap.totalMilestonesAllPaths} milestones)
        </div>
        <div class="progress-hero-track" role="progressbar" aria-valuemin="0" aria-valuemax="100" aria-valuenow="${snap.topicsPercent}">
          <div class="progress-hero-fill" style="width:${snap.topicsPercent}%;"></div>
        </div>
      </section>`;

    // 2. Quick Statistics (2x2 mobile / 4-column wide)
    const statsCards = [
      {
        id: "progStatPrograms",
        title: "Programs Passed",
        value: String(snap.successfulPrograms),
        accentClass: "accent-success",
        icon: "&lt;/&gt;"
      },
      {
        id: "progStatTopics",
        title: "Topics Done",
        value: String(snap.completedCount),
        accentClass: "accent-primary",
        icon: "🎓"
      },
      {
        id: "progStatQuiz",
        title: "Quiz Score",
        value: `${snap.displayedQuizAverage}%`,
        accentClass: "accent-warning",
        icon: "★"
      },
      {
        id: "progStatStreak",
        title: "Day Streak",
        value: `${snap.streakDays}d`,
        accentClass: "accent-error",
        icon: "🔥"
      }
    ];

    const quickStatsHtml = `
      <section class="progress-stats-grid" aria-label="Quick Statistics">
        ${statsCards.map(s => `
          <div class="progress-stat-card ${s.accentClass}" id="${s.id}">
            <div class="progress-stat-icon" aria-hidden="true">${s.icon}</div>
            <div class="progress-stat-value">${getEscaped(s.value)}</div>
            <div class="progress-stat-label">${getEscaped(s.title)}</div>
          </div>
        `).join("")}
      </section>`;

    // 3. Performance & Execution Charts Card
    const chartsHtml = `
      <section class="card progress-card" id="progressChartsCard">
        <div class="progress-card-head">
          <div class="progress-head-icon primary-tint" aria-hidden="true">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor"><path d="M5 9.2h3V19H5V9.2zM10.6 5h2.8v14h-2.8V5zm5.6 8H19v6h-2.8v-6z"/></svg>
          </div>
          <div>
            <div class="section-title">Performance &amp; Execution Charts</div>
            <div class="section-sub">Live completion rings and per-language compiler activity</div>
          </div>
        </div>

        <div class="progress-charts-row">
          ${renderConcentricSvg(snap.topicsFraction, snap.roadmapFraction, snap.passRateFraction, snap.topicsPercent)}
          <div class="progress-ring-legend">
            <div class="progress-legend-row">
              <span class="progress-legend-key"><span class="legend-dot-sm dot-primary"></span>Curriculum Topics</span>
              <span class="progress-legend-val">${snap.topicsPercent}%</span>
            </div>
            <div class="progress-legend-row">
              <span class="progress-legend-key"><span class="legend-dot-sm dot-secondary"></span>Career Roadmaps</span>
              <span class="progress-legend-val">${snap.overallRoadmapPercent}%</span>
            </div>
            <div class="progress-legend-row">
              <span class="progress-legend-key"><span class="legend-dot-sm dot-success"></span>Compiler Pass Rate</span>
              <span class="progress-legend-val">${snap.totalRuns > 0 ? `${snap.passRatePercent}%` : "0%"}</span>
            </div>
          </div>
        </div>

        ${renderLanguageActivitySection(snap)}
      </section>`;

    // 4. Achievements & Badges Card
    const badgesHtml = `
      <section class="card progress-card" id="progressAchievementsCard">
        <div class="progress-card-head">
          <div class="progress-head-icon purple-tint" aria-hidden="true">🏆</div>
          <div>
            <div class="section-title">Achievements &amp; Badges (${unlockedCount}/${snap.badges.length})</div>
            <div class="section-sub">Unlock milestones as you complete lessons and runs</div>
          </div>
        </div>
        <div class="progress-badges-flow">
          ${snap.badges.map(b => `
            <div class="progress-badge-pill ${b.unlocked ? "unlocked" : ""}" title="${getEscaped(b.desc)}">
              <span aria-hidden="true">${b.unlocked ? "🏆" : "🔒"}</span>
              <span>${getEscaped(b.title)} (${getEscaped(b.progress)})</span>
            </div>
          `).join("")}
        </div>
      </section>`;

    // 5. Learning Paths Progress
    const pathsHtml = `
      <section class="progress-list-section" id="progressLearningPathsSection">
        <div class="progress-section-header">
          <div class="section-title">Learning Paths Progress</div>
          <span class="progress-section-count">${snap.pathProgressList.length} Tracks</span>
        </div>
        <div class="progress-cards-stack">
          ${snap.pathProgressList.map(p => `
            <button class="progress-path-card" onclick="openRoadmapPath('${getEscaped(p.pathId)}')" type="button"
              style="--path-accent:${getEscaped(p.accentColor)};">
              <div class="progress-path-top">
                <div class="progress-path-left">
                  <div class="progress-path-icon" aria-hidden="true">🧭</div>
                  <div>
                    <div class="progress-path-title">${getEscaped(p.title)}</div>
                    <div class="progress-path-meta">${getEscaped(p.badge)} • ${getEscaped(p.estimatedWeeks)}</div>
                  </div>
                </div>
                <div class="progress-path-right">
                  <span class="progress-path-pct-pill">${p.progressPercent}%</span>
                  <span class="progress-path-chevron" aria-hidden="true">›</span>
                </div>
              </div>
              <div class="progress-path-track">
                <div class="progress-path-fill" style="width:${p.progressPercent}%;"></div>
              </div>
              <div class="progress-path-footer">
                <span>${p.completedMilestones}/${p.totalMilestones} Milestones Completed</span>
                ${p.bestQuizScorePercent !== null
                  ? `<span class="progress-path-quiz">Best Quiz: ${p.bestQuizScorePercent}% (${p.quizAttemptsCount}x)</span>`
                  : ""}
              </div>
            </button>
          `).join("")}
        </div>
      </section>`;

    // 6. Saved Quiz Scores
    const quizSectionHtml = `
      <section class="progress-list-section" id="progressQuizScoresSection">
        <div class="progress-section-header">
          <div class="section-title">Saved Quiz Scores</div>
          <span class="progress-section-count">${snap.quizScores.length} Recorded</span>
        </div>
        ${snap.quizScores.length ? `
          <div class="progress-cards-stack">
            ${snap.quizScores.map(q => `
              <div class="card progress-quiz-card">
                <div class="progress-quiz-left">
                  <div class="progress-quiz-icon" aria-hidden="true">📝</div>
                  <div style="min-width:0;">
                    <div class="progress-quiz-title">${getEscaped(q.title)}</div>
                    <div class="progress-quiz-sub">Latest: ${q.latestScorePercent}% (${q.correctAnswers}/${q.totalQuestions}) • ${q.attemptsCount} attempt(s)</div>
                  </div>
                </div>
                <span class="progress-best-quiz-pill">Best ${q.bestScorePercent}%</span>
              </div>
            `).join("")}
          </div>
        ` : `
          <div class="card progress-card">
            <div class="progress-empty-cta-row">
              <span class="section-sub" style="flex:1;">No saved quiz scores yet. Complete a Quiz Zone session or course quiz to save your scores.</span>
              <button class="btn btn-primary" style="min-height:40px;" onclick="navigateTo('quiz-zone')" type="button">Take Quiz</button>
            </div>
          </div>
        `}
      </section>`;

    // 7. Recent Activity History
    const activityHtml = `
      <section class="card progress-card" id="progressActivityHistoryCard">
        <div class="progress-section-header">
          <div class="progress-card-head" style="gap:8px;">
            <span aria-hidden="true" style="color:var(--indigo);font-size:1.05rem;">🕒</span>
            <div class="section-title">Recent Activity History</div>
          </div>
          <span class="progress-section-count">${snap.recentActivity.length} events</span>
        </div>
        ${snap.recentActivity.length === 0 ? `
          <div class="progress-empty-cta-row">
            <span class="section-sub" style="flex:1;">No coding or quiz history yet.</span>
            <button class="btn btn-primary" style="min-height:40px;" onclick="openPracticeMode('coding_problems')" type="button">▶ Practice</button>
          </div>
        ` : `
          <div class="progress-cards-stack">
            ${snap.recentActivity.slice(0, 6).map(item => {
              const stKey = item.status || "PRACTICED";
              const stClass = stKey === "SUCCESS" ? "st-success"
                : stKey === "FAILED" ? "st-failed"
                : stKey === "COMPLETED" ? "st-completed"
                : "st-practiced";
              const stLabel = STATUS_LABELS[stKey] || "Practiced";
              const relTime = formatRelTime(item.timestampMillis);
              return `
                <div class="progress-activity-row">
                  <span class="progress-activity-dot ${stClass}"></span>
                  <div class="progress-activity-body">
                    <div class="progress-activity-title">${getEscaped(item.title)}</div>
                    <div class="progress-activity-meta">${getEscaped(item.languageLabel || "PBrain")} • ${getEscaped(relTime)}</div>
                  </div>
                  <span class="progress-activity-pill ${stClass}">${getEscaped(stLabel)}</span>
                </div>`;
            }).join("")}
          </div>
        `}
      </section>`;

    // 8. Course Track Breakdown
    const courseBreakdownHtml = `
      <section class="progress-list-section" id="progressCourseBreakdownSection">
        <div class="progress-section-header">
          <div class="section-title">Course Track Breakdown</div>
          <span class="progress-section-count">${snap.tracks.length} Courses</span>
        </div>
        <div class="progress-cards-stack">
          ${snap.tracks.map(t => {
            const done = snap.completedTrackIds.includes(t.id);
            const lessonIds = (typeof appState !== "undefined" && Array.isArray(appState.completedLessonIds)) ? appState.completedLessonIds : [];
            const prefix = `${t.id}::`;
            const doneInTrack = done ? t.lessons : lessonIds.filter(k => String(k).startsWith(prefix)).length;
            const coursePct = t.lessons > 0 ? Math.min(100, Math.round((doneInTrack / t.lessons) * 100)) : 0;
            const courseQuiz = snap.quizScoresByCourseId[t.id] || null;
            const quizPart = courseQuiz ? ` • Best Quiz: ${courseQuiz.bestScorePercent}%` : "";
            const statusText = done ? "✓ Completed" : (doneInTrack > 0 ? `${doneInTrack}/${t.lessons} (${coursePct}%)` : "In Progress");
            return `
              <button class="progress-course-card" onclick="openTrackInLearn('${getEscaped(t.id)}')" type="button">
                <div class="progress-course-left">
                  <span class="progress-course-dot" style="background:${getEscaped(t.color)};"></span>
                  <div style="min-width:0;">
                    <div class="progress-course-title">${getEscaped(t.title)}</div>
                    <div class="progress-course-sub">${t.lessons} lessons • ${getEscaped(t.level)}${getEscaped(quizPart)}</div>
                  </div>
                </div>
                <span class="progress-course-status ${done ? "done" : ""}">${statusText}</span>
              </button>`;
          }).join("")}
        </div>
      </section>`;

    root.innerHTML = [
      heroHtml,
      quickStatsHtml,
      chartsHtml,
      badgesHtml,
      pathsHtml,
      quizSectionHtml,
      activityHtml,
      courseBreakdownHtml
    ].join("");
  }

  return {
    render,
    computeSnapshot
  };
})();

if (typeof module !== "undefined" && module.exports) {
  module.exports = { PBrainProgress };
}
