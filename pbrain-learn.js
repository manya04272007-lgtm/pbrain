// PBrain Learn Zone — Exact 1:1 Android LearnScreen.kt + TopicCard Parity
const PBrainLearn = (() => {
  const CATEGORY_FILTERS = ["All", "Languages", "DSA", "Data & AI", "Systems & Career"];

  const LEARN_TIERS = [
    {
      id: "All",
      label: "All Levels",
      cardTitle: "All Topics",
      subtitle: "All beginner, intermediate and advanced programming & AI tracks",
      accent: "#2563EB",
      icon: `<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/></svg>`
    },
    {
      id: "Basic",
      label: "Basic",
      cardTitle: "Basic Topics",
      subtitle: "Syntax, variables, loops, arrays & CLI essentials",
      accent: "#059669",
      icon: `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/><path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/></svg>`
    },
    {
      id: "Intermediate",
      label: "Intermediate",
      cardTitle: "Intermediate Topics",
      subtitle: "OOP, STL, Collections, DSA trees, statistics & interviews",
      accent: "#D97706",
      icon: `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><polyline points="4 17 10 11 4 5"/><line x1="12" y1="19" x2="20" y2="19"/></svg>`
    },
    {
      id: "Advanced",
      label: "Advanced",
      cardTitle: "Advanced Topics",
      subtitle: "Machine Learning, GenAI transformers, system security & DP",
      accent: "#7C3AED",
      icon: `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M4.5 16.5c-1.5 1.26-2 5-2 5s3.74-.5 5-2c.71-.84.7-2.13-.09-2.91a2.18 2.18 0 0 0-2.91-.09z"/><path d="m12 15-3-3a22 22 0 0 1 2-3.95A12.88 12.88 0 0 1 22 2c0 2.72-.78 7.5-6 11a22.35 22.35 0 0 1-4 2z"/><path d="M9 12H4s.55-3.03 2-4c1.62-1.08 5 0 5 0"/><path d="M12 15v5s3.03-.55 4-2c1.08-1.62 0-5 0-5"/></svg>`
    }
  ];

  const EMBLEM_CONFIG = {
    lang_c: { badge: "C", bg: "#2563EB" },
    lang_cpp: { badge: "C++", bg: "#7C3AED" },
    lang_python: { badge: "Py", bg: "#059669" },
    lang_java: { badge: "☕", bg: "#D97706" },
    lang_html_css: { badge: "</>", bg: "#E11D48" },
    cyber_security: { badge: "🛡️", bg: "#0F766E" }
  };

  function getEscaped(str) {
    if (typeof escapeHtml === "function") return escapeHtml(str);
    return String(str == null ? "" : str)
      .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
  }

  function classifyTopicTier(topic) {
    switch (topic && topic.id) {
      case "lang_c":
      case "lang_python":
      case "lang_html_css":
      case "linux":
        return "Basic";
      case "lang_cpp":
      case "lang_java":
      case "r_programming":
      case "data_science":
      case "dsa":
      case "campus_prep":
        return "Intermediate";
      case "machine_learning":
      case "ai":
      case "cyber_security":
        return "Advanced";
      default:
        return topic && topic.level ? topic.level : "Intermediate";
    }
  }

  function matchesCategory(topic, filter) {
    if (!topic) return false;
    switch (filter) {
      case "Languages":
        return ["lang_c", "lang_cpp", "lang_python", "lang_java", "lang_html_css", "cyber_security"].includes(topic.id);
      case "DSA":
        return topic.id === "dsa";
      case "Data & AI":
        return ["r_programming", "data_science", "machine_learning", "ai"].includes(topic.id);
      case "Systems & Career":
        return ["linux", "campus_prep", "dsa"].includes(topic.id);
      default:
        return true;
    }
  }

  function getCategoryIconSvg(topicId) {
    switch (topicId) {
      case "linux":
        return `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="4 17 10 11 4 5"/><line x1="12" y1="19" x2="20" y2="19"/></svg>`;
      case "r_programming":
        return `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="20" x2="18" y2="10"/><line x1="12" y1="20" x2="12" y2="4"/><line x1="6" y1="20" x2="6" y2="14"/></svg>`;
      case "data_science":
        return `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 3v18h18"/><path d="m19 9-5 5-4-4-3 3"/></svg>`;
      case "machine_learning":
        return `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="6" cy="6" r="2.5"/><circle cx="18" cy="6" r="2.5"/><circle cx="12" cy="18" r="2.5"/><path d="M8.1 7.4 10.7 16"/><path d="M15.9 7.4 13.3 16"/><path d="M8.5 6h7"/></svg>`;
      case "ai":
        return `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="m12 3-1.912 5.813a2 2 0 0 1-1.275 1.275L3 12l5.813 1.912a2 2 0 0 1 1.275 1.275L12 21l1.912-5.813a2 2 0 0 1 1.275-1.275L21 12l-5.813-1.912a2 2 0 0 1-1.275-1.275L12 3Z"/></svg>`;
      case "campus_prep":
        return `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="2" y="7" width="20" height="14" rx="2"/><path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16"/></svg>`;
      case "dsa":
        return `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="5" r="2.5"/><circle cx="6" cy="17" r="2.5"/><circle cx="18" cy="17" r="2.5"/><path d="M10.5 7 7.2 15"/><path d="M13.5 7 16.8 15"/></svg>`;
      default:
        return `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="m16 18 6-6-6-6"/><path d="m8 6-6 6 6 6"/></svg>`;
    }
  }

  function hexToRgba(hex, alpha) {
    const clean = String(hex || "#2563EB").replace("#", "");
    if (clean.length !== 6) return `rgba(37, 99, 235, ${alpha})`;
    const r = parseInt(clean.slice(0, 2), 16);
    const g = parseInt(clean.slice(2, 4), 16);
    const b = parseInt(clean.slice(4, 6), 16);
    return `rgba(${r}, ${g}, ${b}, ${alpha})`;
  }

  function getTrackProgress(topic, state) {
    const completedTracks = Array.isArray(state.completedTrackIds) ? state.completedTrackIds : [];
    const completedLessons = Array.isArray(state.completedLessonIds) ? state.completedLessonIds : [];
    const totalLessons = Math.max(0, Number(topic.lessons) || 0);
    const isCompleted = completedTracks.includes(topic.id);
    if (isCompleted) {
      return { isCompleted: true, doneLessons: totalLessons, totalLessons, pct: 100 };
    }
    const prefix = `${topic.id}::`;
    const doneLessons = completedLessons.filter(k => String(k).startsWith(prefix)).length;
    const pct = totalLessons > 0 ? Math.min(100, Math.round((doneLessons / totalLessons) * 100)) : 0;
    return { isCompleted: false, doneLessons, totalLessons, pct };
  }

  function renderEmblemHtml(topic) {
    const emb = EMBLEM_CONFIG[topic.id];
    if (emb) {
      return `<div class="learn-topic-emblem" style="background:${getEscaped(emb.bg)};" aria-hidden="true">${getEscaped(emb.badge)}</div>`;
    }
    const accent = topic.color || "#2563EB";
    return `<div class="learn-topic-icon-box" style="background:${hexToRgba(accent, 0.16)};color:${getEscaped(accent)};" aria-hidden="true">${getCategoryIconSvg(topic.id)}</div>`;
  }

  function renderTopicCard(topic, state) {
    const prog = getTrackProgress(topic, state);
    const bookmarkedIds = Array.isArray(state.bookmarkedTrackIds) ? state.bookmarkedTrackIds : [];
    const isBookmarked = bookmarkedIds.includes(topic.id);
    const accent = topic.color || "#2563EB";
    const desc = topic.subtitle || topic.summary || "";
    const tagLabel = topic.tag || topic.category;
    const tierLabel = classifyTopicTier(topic);

    return `
      <article class="learn-topic-card ${prog.isCompleted ? "is-completed" : ""}" data-track-id="${getEscaped(topic.id)}" onclick="PBrainLearn.openCourse('${getEscaped(topic.id)}')">
        <div class="learn-topic-top">
          ${renderEmblemHtml(topic)}
          <div class="learn-topic-main">
            <div class="learn-topic-title-row">
              <h3 class="learn-topic-title">${getEscaped(topic.title)}</h3>
              <button
                class="learn-bookmark-btn ${isBookmarked ? "active" : ""}"
                type="button"
                aria-label="${isBookmarked ? "Remove bookmark for " + getEscaped(topic.title) : "Bookmark " + getEscaped(topic.title)}"
                title="${isBookmarked ? "Bookmarked" : "Bookmark"}"
                onclick="event.stopPropagation(); PBrainLearn.toggleBookmark('${getEscaped(topic.id)}')">
                ${isBookmarked
                  ? `<svg width="19" height="19" viewBox="0 0 24 24" fill="currentColor" stroke="currentColor" stroke-width="1.8"><path d="M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z"/></svg>`
                  : `<svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z"/></svg>`}
              </button>
            </div>
            <p class="learn-topic-sub">${getEscaped(desc)}</p>
            <div class="learn-topic-pills">
              <span class="learn-tag-pill" style="background:${hexToRgba(accent, 0.14)};color:${getEscaped(accent)};">${getEscaped(tagLabel)}</span>
              <span class="learn-lessons-pill">${topic.lessons} Lessons</span>
              <span class="learn-level-mini">${getEscaped(tierLabel)}</span>
              ${prog.isCompleted
                ? `<span class="learn-completed-badge"><svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>Completed</span>`
                : (prog.doneLessons > 0
                  ? `<span class="learn-inprog-badge">${prog.doneLessons}/${prog.totalLessons} (${prog.pct}%)</span>`
                  : "")}
            </div>
            ${(prog.doneLessons > 0 || prog.isCompleted)
              ? `<div class="learn-card-progress-track"><div class="learn-card-progress-fill" style="width:${prog.pct}%;background:${prog.isCompleted ? "var(--emerald)" : getEscaped(accent)};"></div></div>`
              : ""}
            <div class="learn-topic-actions">
              <button class="learn-open-btn" type="button" onclick="event.stopPropagation(); PBrainLearn.openCourse('${getEscaped(topic.id)}')">Open Course →</button>
              <button class="learn-done-btn ${prog.isCompleted ? "done" : ""}" type="button" onclick="event.stopPropagation(); PBrainLearn.toggleComplete('${getEscaped(topic.id)}')">${prog.isCompleted ? "Completed ✓" : "Mark Done"}</button>
            </div>
          </div>
        </div>
      </article>`;
  }

  function renderHeroHtml(tracks, state, selectedTier) {
    const totalCount = tracks.length;
    const totalLessons = tracks.reduce((sum, t) => sum + (Number(t.lessons) || 0), 0);
    const completedCount = (Array.isArray(state.completedTrackIds) ? state.completedTrackIds : []).length;
    const pct = totalCount > 0 ? Math.min(100, Math.round((completedCount / totalCount) * 100)) : 0;
    const activeTierObj = LEARN_TIERS.find(t => t.id === selectedTier) || LEARN_TIERS[0];

    return `
      <div class="learn-hero-card" id="learnOverviewCard">
        <div class="learn-hero-top">
          <div style="flex:1;min-width:0;">
            <h2 class="learn-hero-title">Structured Learning Tracks</h2>
            <p class="learn-hero-stats" id="learnProgressSummary">${totalCount} Courses • ${totalLessons} Lessons • ${completedCount} Completed</p>
          </div>
          <span class="learn-hero-pct-badge" id="learnPctBadge">${pct}%</span>
        </div>
        <div class="learn-hero-progress-track">
          <div class="learn-hero-progress-fill" id="learnProgressBar" style="width:${pct}%;"></div>
        </div>
        <div class="learn-tier-row" id="learnTierChips" role="tablist" aria-label="Skill Tiers">
          ${LEARN_TIERS.map(tier => {
            const active = selectedTier === tier.id;
            const styleAttr = active
              ? `style="background:${tier.accent};border-color:${tier.accent};color:#ffffff;"`
              : `style="border-color:var(--border-strong);"`;
            const iconStyle = active ? `style="color:#ffffff;"` : `style="color:${tier.accent};"`;
            return `
              <button class="learn-tier-pill ${active ? "active" : ""}" ${styleAttr} data-tier="${getEscaped(tier.id)}" onclick="PBrainLearn.selectTier('${getEscaped(tier.id)}')" type="button">
                <span class="learn-tier-icon" ${iconStyle}>${tier.icon}</span>
                <span>${getEscaped(tier.label)}</span>
              </button>`;
          }).join("")}
        </div>
        ${selectedTier !== "All"
          ? `<div class="learn-tier-subtitle" id="learnTierSubtitle">${getEscaped(activeTierObj.subtitle)}</div>`
          : ""}
      </div>`;
  }

  function renderSkillTiersHtml(tracks, state, selectedTier) {
    const tierDefs = LEARN_TIERS.filter(t => t.id !== "All");
    const completedTracks = new Set(Array.isArray(state.completedTrackIds) ? state.completedTrackIds : []);

    return `
      <section class="learn-tiers-section" id="learnSkillTiersSection">
        <h2 class="learn-tiers-heading">Learning Progression: Basic -> Intermediate -> Advanced</h2>
        <div class="learn-tiers-grid">
          ${tierDefs.map(tier => {
            const tierTopics = tracks.filter(t => classifyTopicTier(t) === tier.id);
            const highlighted = selectedTier === tier.id;
            return `
              <div class="learn-tier-breakdown-card ${highlighted ? "highlighted" : ""}" style="${highlighted ? `border-color:${tier.accent};border-width:1.5px;` : ""}" onclick="PBrainLearn.toggleTierCard('${getEscaped(tier.id)}')">
                <div class="learn-tier-card-head">
                  <div class="learn-tier-card-icon" style="background:${hexToRgba(tier.accent, 0.16)};color:${tier.accent};">${tier.icon}</div>
                  <div>
                    <div class="learn-tier-card-title">${getEscaped(tier.cardTitle)}</div>
                    <div class="learn-tier-card-count" style="color:${tier.accent};">${tierTopics.length} Modules</div>
                  </div>
                </div>
                <p class="learn-tier-card-sub">${getEscaped(tier.subtitle)}</p>
                <div class="learn-tier-topic-list">
                  ${tierTopics.map(topic => {
                    const done = completedTracks.has(topic.id);
                    return `
                      <button class="learn-tier-topic-item" type="button" onclick="event.stopPropagation(); PBrainLearn.openCourse('${getEscaped(topic.id)}')">
                        <span class="learn-tier-topic-name">${getEscaped(topic.title)}</span>
                        ${done
                          ? `<span class="learn-tier-check" aria-label="Completed"><svg width="15" height="15" viewBox="0 0 24 24" fill="currentColor"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg></span>`
                          : `<span class="learn-tier-lessons-tag" style="color:${tier.accent};">${topic.lessons}L</span>`}
                      </button>`;
                  }).join("")}
                </div>
              </div>`;
          }).join("")}
        </div>
      </section>`;
  }

  function renderInfoZoneHtml() {
    return `
      <section class="learn-info-card" id="learnStudyGuideCard">
        <div class="learn-info-head">
          <span class="learn-info-bulb" aria-hidden="true">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M15 14c.2-1 .7-1.7 1.5-2.5 1-.9 1.5-2.2 1.5-3.5A6 6 0 0 0 6 8c0 1 .2 2.2 1.5 3.5.7.7 1.3 1.5 1.5 2.5"/><path d="M9 18h6"/><path d="M10 22h4"/></svg>
          </span>
          <h2 class="learn-info-title">PBrain Information &amp; Learning Workflow</h2>
        </div>
        <p class="learn-info-body">1. Learn core theory inside the Information Zone -&gt; 2. Trace algorithms visually in DSA Studio -&gt; 3. Validate solutions in the live Compiler &amp; Practice Zone.</p>
        <div class="learn-info-actions">
          <button class="learn-workflow-btn primary" type="button" onclick="openDsaCourseHub()">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="m12 3-1.912 5.813a2 2 0 0 1-1.275 1.275L3 12l5.813 1.912a2 2 0 0 1 1.275 1.275L12 21l1.912-5.813a2 2 0 0 1 1.275-1.275L21 12l-5.813-1.912a2 2 0 0 1-1.275-1.275L12 3Z"/></svg>
            <span>DSA Course Hub</span>
          </button>
          <button class="learn-workflow-btn secondary" type="button" onclick="navigateTo('practice')">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="m16 18 6-6-6-6"/><path d="m8 6-6 6 6 6"/></svg>
            <span>Practice Zone</span>
          </button>
        </div>
      </section>`;
  }

  function render() {
    const tracks = typeof TRACKS !== "undefined" ? TRACKS : [];
    const state = typeof appState !== "undefined" ? appState : {};
    const filter = typeof activeLearnFilter !== "undefined" ? activeLearnFilter : "All";
    const tier = typeof activeLearnTier !== "undefined" ? activeLearnTier : "All";

    const heroHost = document.getElementById("learnHeroHost");
    if (heroHost) heroHost.innerHTML = renderHeroHtml(tracks, state, tier);

    const chipsHost = document.getElementById("learnFilterChips");
    if (chipsHost) {
      chipsHost.innerHTML = CATEGORY_FILTERS.map(f =>
        `<button class="chip ${filter === f ? "active" : ""}" onclick="PBrainLearn.selectFilter('${getEscaped(f)}')" type="button">${getEscaped(f)}</button>`
      ).join("");
    }

    const filteredTopics = tracks.filter(t =>
      matchesCategory(t, filter) && (tier === "All" || classifyTopicTier(t) === tier)
    );

    const gridHost = document.getElementById("learnTracksGrid");
    if (gridHost) {
      if (!filteredTopics.length) {
        gridHost.className = "learn-empty-host";
        gridHost.innerHTML = `
          <div class="learn-empty-card">
            <div class="learn-empty-title">No courses match both '${getEscaped(filter)}' and '${getEscaped(tier)}'</div>
            <button class="btn btn-outline" onclick="PBrainLearn.resetFilters()" type="button">Show All Courses</button>
          </div>`;
      } else {
        gridHost.className = "learn-topics-grid";
        gridHost.innerHTML = filteredTopics.map(t => renderTopicCard(t, state)).join("");
      }
    }

    const tiersHost = document.getElementById("learnSkillTiersHost");
    if (tiersHost) tiersHost.innerHTML = renderSkillTiersHtml(tracks, state, tier);

    const infoHost = document.getElementById("learnInfoZoneHost");
    if (infoHost) infoHost.innerHTML = renderInfoZoneHtml();
  }

  return {
    CATEGORY_FILTERS,
    LEARN_TIERS,
    classifyTopicTier,
    matchesCategory,
    getTrackProgress,
    render,
    selectFilter(f) {
      if (typeof activeLearnFilter !== "undefined") activeLearnFilter = f || "All";
      render();
    },
    selectTier(t) {
      if (typeof activeLearnTier !== "undefined") activeLearnTier = t || "All";
      render();
    },
    toggleTierCard(t) {
      if (typeof activeLearnTier !== "undefined") {
        activeLearnTier = activeLearnTier === t ? "All" : t;
      }
      render();
    },
    resetFilters() {
      if (typeof activeLearnFilter !== "undefined") activeLearnFilter = "All";
      if (typeof activeLearnTier !== "undefined") activeLearnTier = "All";
      render();
    },
    openCourse(trackId) {
      if (typeof openLessonReader === "function") {
        openLessonReader(trackId);
      } else if (typeof PBrainCourseHub !== "undefined") {
        PBrainCourseHub.open(trackId);
      }
    },
    toggleBookmark(trackId) {
      if (typeof PBrainProfile !== "undefined" && PBrainProfile.toggleBookmark) {
        PBrainProfile.toggleBookmark(trackId);
      } else if (typeof appState !== "undefined") {
        if (!Array.isArray(appState.bookmarkedTrackIds)) appState.bookmarkedTrackIds = [];
        const idx = appState.bookmarkedTrackIds.indexOf(trackId);
        if (idx >= 0) appState.bookmarkedTrackIds.splice(idx, 1);
        else appState.bookmarkedTrackIds.push(trackId);
        if (typeof saveAppState === "function") saveAppState();
      }
      render();
      if (typeof PBrainCourseHub !== "undefined" && typeof activeTrackId !== "undefined" && activeTrackId === trackId) {
        PBrainCourseHub.refresh();
      }
    },
    toggleComplete(trackId) {
      if (typeof toggleTrackComplete === "function") {
        toggleTrackComplete(trackId);
      }
    }
  };
})();

if (typeof module !== "undefined" && module.exports) {
  module.exports = { PBrainLearn };
}
