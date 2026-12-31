/* PBrain Dev Memes — Responsive Masonry Image Gallery (32 unique student-friendly pictures) */
const PBrainDevMemes = (() => {
  const STORAGE_KEY = "pbrain_dev_memes_likes_v1";

  const CATEGORIES = [
    { id: "all", label: "All", color: "#7C3AED" },
    { id: "programming", label: "Programming", color: "#2563EB" },
    { id: "java", label: "Java", color: "#EA580C" },
    { id: "python", label: "Python", color: "#0284C7" },
    { id: "cpp", label: "C/C++", color: "#4F46E5" },
    { id: "debugging", label: "Debugging", color: "#E11D48" },
    { id: "college", label: "College Life", color: "#059669" },
    { id: "exams", label: "Exams", color: "#D97706" },
    { id: "devlife", label: "Developer Life", color: "#9333EA" },
    { id: "fails", label: "Coding Fails", color: "#DC2626" }
  ];

  const MEMES = [
    { id: "prog_hello_world", cat: "programming", caption: "Day 1 vs. Day 100 of learning to code", src: "./assets/memes/meme_prog_hello_world.jpg", ratio: 1.339, likes: 284 },
    { id: "java_factory", cat: "java", caption: "OrderFactoryFactoryInterface — peak clean code", src: "./assets/memes/meme_java_factory.jpg", ratio: 0.891, likes: 398 },
    { id: "python_indentation", cat: "python", caption: "Came for no semicolons, stayed for IndentationError", src: "./assets/memes/meme_python_indentation.jpg", ratio: 0.744, likes: 487 },
    { id: "cpp_pointer_maze", cat: "cpp", caption: "Which way did **ptr even point?!", src: "./assets/memes/meme_cpp_pointer_maze.jpg", ratio: 1.000, likes: 391 },
    { id: "debug_commented_out", cat: "debugging", caption: "Bug officially resolved — technically", src: "./assets/memes/meme_debug_commented_out.jpg", ratio: 0.966, likes: 468 },
    { id: "college_lab_demo", cat: "college", caption: "Code works 5 seconds AFTER the professor leaves", src: "./assets/memes/meme_college_lab_demo.jpg", ratio: 1.000, likes: 524 },
    { id: "exam_paper_rocket", cat: "exams", caption: "Syllabus studied vs. actual CS exam paper", src: "./assets/memes/meme_exam_paper_rocket.jpg", ratio: 1.339, likes: 541 },
    { id: "dev_tony_snake", cat: "devlife", caption: "Meet Tony — zero bugs since day one", src: "./assets/memes/meme_dev_tony_snake.jpg", ratio: 1.034, likes: 294 },
    { id: "fail_friday_push", cat: "fails", caption: "Deploying to prod at 5 PM on a Friday", src: "./assets/memes/meme_fail_friday_push.jpg", ratio: 1.000, likes: 462 },

    { id: "prog_light_mode", cat: "programming", caption: "Accidentally switching to Light Mode at 2 AM", src: "./assets/memes/meme_prog_light_mode.jpg", ratio: 1.339, likes: 419 },
    { id: "java_big_monitor", cat: "java", caption: "One Java class name = one ultrawide screen", src: "./assets/memes/meme_java_big_monitor.jpg", ratio: 0.995, likes: 315 },
    { id: "python_loki_true", cat: "python", caption: "Python when you write lowercase true", src: "./assets/memes/meme_python_loki_true.jpg", ratio: 1.419, likes: 356 },
    { id: "cpp_semicolon_train", cat: "cpp", caption: "One tiny missing ; stops the entire C++ build", src: "./assets/memes/meme_cpp_semicolon_train.jpg", ratio: 1.339, likes: 445 },
    { id: "debug_no_internet", cat: "debugging", caption: "Debugging offline hits different", src: "./assets/memes/meme_debug_no_internet.jpg", ratio: 0.757, likes: 403 },
    { id: "college_group_proj", cat: "college", caption: "Every college group coding project ever", src: "./assets/memes/meme_college_group_proj.jpg", ratio: 1.339, likes: 496 },
    { id: "exam_viva_404", cat: "exams", caption: "Brain status during the CS viva: 404 Not Found", src: "./assets/memes/meme_exam_viva_404.jpg", ratio: 1.000, likes: 478 },
    { id: "dev_two_states", cat: "devlife", caption: "Switching between these two moods every 10 min", src: "./assets/memes/meme_dev_two_states.jpg", ratio: 1.346, likes: 436 },
    { id: "fail_css_center", cat: "fails", caption: "Three hours later, the <div> is almost centered", src: "./assets/memes/meme_fail_css_center.jpg", ratio: 1.339, likes: 415 },

    { id: "prog_cat_tcp", cat: "programming", caption: "My code doing literally what I told it + TCP vs UDP", src: "./assets/memes/meme_prog_cat_tcp.jpg", ratio: 1.905, likes: 342 },
    { id: "java_starter_pack", cat: "java", caption: "The complete Java dev starter pack", src: "./assets/memes/meme_java_starter_pack.jpg", ratio: 0.737, likes: 364 },
    { id: "python_bite_error", cat: "python", caption: "No, it hurts you with IndentationError", src: "./assets/memes/meme_python_bite_error.jpg", ratio: 1.005, likes: 412 },
    { id: "cpp_segfault_box", cat: "cpp", caption: "Accessing arr[5] on a size-5 array: surprise!", src: "./assets/memes/meme_cpp_segfault_box.jpg", ratio: 1.000, likes: 374 },
    { id: "debug_missing_comma", cat: "debugging", caption: "Two hours later: it was a single comma", src: "./assets/memes/meme_debug_missing_comma.jpg", ratio: 0.994, likes: 327 },
    { id: "college_student_vs_job", cat: "college", caption: "Student speed vs. salaried speed + Scooby bug", src: "./assets/memes/meme_college_student_vs_job.jpg", ratio: 1.905, likes: 312 },
    { id: "exam_dry_run", cat: "exams", caption: "Dry-running nested for-loops by hand in exams", src: "./assets/memes/meme_exam_dry_run.jpg", ratio: 1.339, likes: 359 },
    { id: "fail_noahs_code", cat: "fails", caption: "Stitched together from 6 sources — somehow runs!", src: "./assets/memes/meme_fail_noahs_code.jpg", ratio: 0.792, likes: 389 },

    { id: "java_semicolon_love", cat: "java", caption: "True love in Java looks like this", src: "./assets/memes/meme_java_semicolon_love.jpg", ratio: 0.822, likes: 276 },
    { id: "python_posture", cat: "python", caption: "Posture check! Sit straight while coding", src: "./assets/memes/meme_python_posture.jpg", ratio: 1.000, likes: 508 },
    { id: "java_gru_lines", cat: "java", caption: "Never rank developers by lines of code", src: "./assets/memes/meme_java_gru_lines.jpg", ratio: 1.502, likes: 451 },
    { id: "python_snake_real", cat: "python", caption: "Expectation vs. reality of Python dev life", src: "./assets/memes/meme_python_snake_real.jpg", ratio: 0.911, likes: 263 },
    { id: "java_abstraction", cat: "java", caption: "Layers of abstraction level: Java", src: "./assets/memes/meme_java_abstraction.jpg", ratio: 1.004, likes: 229 },
    { id: "python_vs_java", cat: "python", caption: "Python dev opening a Java file for the first time", src: "./assets/memes/meme_python_vs_java.jpg", ratio: 0.964, likes: 338 }
  ];

  const catMap = Object.fromEntries(CATEGORIES.map(c => [c.id, c]));
  let activeCategory = "all";
  let shuffleSeed = 0;
  let liked = new Set();
  let containerId = "mfMemesList";
  let lightboxIndex = null;
  let currentList = MEMES.slice();
  let keyBound = false;

  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) liked = new Set(JSON.parse(raw));
  } catch (_) { /* ignore storage errors */ }

  function saveLikes() {
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify([...liked])); } catch (_) { /* ignore */ }
  }

  function esc(str) {
    return String(str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  function seededShuffle(arr, seed) {
    const copy = arr.slice();
    let s = seed * 1664525 + 1013904223;
    for (let i = copy.length - 1; i > 0; i--) {
      s = (s * 1664525 + 1013904223) >>> 0;
      const j = s % (i + 1);
      const t = copy[i]; copy[i] = copy[j]; copy[j] = t;
    }
    return copy;
  }

  function getFiltered() {
    const base = activeCategory === "all" ? MEMES : MEMES.filter(m => m.cat === activeCategory);
    return shuffleSeed === 0 ? base.slice() : seededShuffle(base, shuffleSeed + activeCategory.length * 13);
  }

  function ensureLightbox() {
    let modal = document.getElementById("pbMemeLightbox");
    if (modal) return modal;
    modal = document.createElement("div");
    modal.id = "pbMemeLightbox";
    modal.className = "meme-lightbox";
    modal.setAttribute("role", "dialog");
    modal.setAttribute("aria-modal", "true");
    modal.innerHTML = `
      <div class="meme-lb-inner" onclick="event.stopPropagation()">
        <div class="meme-lb-top">
          <span class="meme-lb-badge" id="pbMemeLbBadge"></span>
          <button class="meme-lb-close" type="button" aria-label="Close viewer" onclick="PBrainDevMemes.closeViewer()">✕</button>
        </div>
        <img class="meme-lb-img" id="pbMemeLbImg" alt="" />
        <div class="meme-lb-bottom">
          <div class="meme-lb-caption" id="pbMemeLbCaption"></div>
          <div class="meme-lb-actions">
            <div class="meme-lb-nav">
              <button class="meme-lb-btn" id="pbMemeLbPrev" type="button" aria-label="Previous meme" onclick="PBrainDevMemes.step(-1)">‹</button>
              <button class="meme-lb-btn" id="pbMemeLbNext" type="button" aria-label="Next meme" onclick="PBrainDevMemes.step(1)">›</button>
            </div>
            <button class="meme-lb-like" id="pbMemeLbLike" type="button" onclick="PBrainDevMemes.toggleActiveLike()"></button>
          </div>
        </div>
      </div>
    `;
    modal.addEventListener("click", closeViewer);
    document.body.appendChild(modal);

    if (!keyBound) {
      keyBound = true;
      document.addEventListener("keydown", e => {
        if (lightboxIndex === null) return;
        if (e.key === "Escape") closeViewer();
        else if (e.key === "ArrowLeft") step(-1);
        else if (e.key === "ArrowRight") step(1);
      });
    }
    return modal;
  }

  function updateLightbox() {
    const modal = ensureLightbox();
    if (lightboxIndex === null || !currentList[lightboxIndex]) {
      modal.classList.remove("open");
      return;
    }
    const m = currentList[lightboxIndex];
    const cat = catMap[m.cat] || CATEGORIES[0];
    const isLiked = liked.has(m.id);
    const badge = document.getElementById("pbMemeLbBadge");
    badge.textContent = `${cat.label} • ${lightboxIndex + 1} / ${currentList.length}`;
    badge.style.background = cat.color;
    const img = document.getElementById("pbMemeLbImg");
    img.src = m.src;
    img.alt = `${cat.label}: ${m.caption}`;
    document.getElementById("pbMemeLbCaption").textContent = m.caption;
    document.getElementById("pbMemeLbPrev").disabled = lightboxIndex <= 0;
    document.getElementById("pbMemeLbNext").disabled = lightboxIndex >= currentList.length - 1;
    const likeBtn = document.getElementById("pbMemeLbLike");
    likeBtn.classList.toggle("liked", isLiked);
    likeBtn.textContent = `${isLiked ? "♥" : "♡"} ${m.likes + (isLiked ? 1 : 0)}`;
    modal.classList.add("open");
  }

  function closeViewer() {
    lightboxIndex = null;
    const modal = document.getElementById("pbMemeLightbox");
    if (modal) modal.classList.remove("open");
  }

  function step(delta) {
    if (lightboxIndex === null) return;
    const next = lightboxIndex + delta;
    if (next >= 0 && next < currentList.length) {
      lightboxIndex = next;
      updateLightbox();
    }
  }

  function render(targetId) {
    if (targetId) containerId = targetId;
    const host = document.getElementById(containerId);
    if (!host) return;
    host.className = "meme-gallery-shell";

    currentList = getFiltered();

    const chipsHtml = CATEGORIES.map(c => {
      const count = c.id === "all" ? MEMES.length : MEMES.filter(m => m.cat === c.id).length;
      const active = c.id === activeCategory;
      return `<button class="meme-cat-chip ${active ? "active" : ""}" style="${active ? `background:${c.color};border-color:${c.color};color:#fff;` : ""}" onclick="PBrainDevMemes.setCategory('${c.id}')" type="button">
        <span>${esc(c.label)}</span>
        <span class="meme-cat-count" style="${active ? "" : `background:${c.color}1f;color:${c.color};`}">${count}</span>
      </button>`;
    }).join("");

    const cardsHtml = currentList.map((m, idx) => {
      const cat = catMap[m.cat] || CATEGORIES[0];
      const isLiked = liked.has(m.id);
      const count = m.likes + (isLiked ? 1 : 0);
      return `<article class="meme-masonry-card" onclick="PBrainDevMemes.openViewer(${idx})">
        <div class="meme-img-wrap" style="aspect-ratio:${m.ratio};">
          <img src="${m.src}" alt="${esc(cat.label + ": " + m.caption)}" loading="eager" decoding="async" onerror="PBrainDevMemes.handleImgError(this, '${m.src}')" />
          <div class="meme-img-fallback"><span>Image unavailable</span><span>Tap to open</span></div>
          <span class="meme-pill-tag" style="background:${cat.color}e6;">${esc(cat.label)}</span>
        </div>
        <div class="meme-card-footer">
          <div class="meme-caption">${esc(m.caption)}</div>
          <button class="meme-like-btn ${isLiked ? "liked" : ""}" type="button" aria-label="${isLiked ? "Unlike meme" : "Like meme"}" onclick="event.stopPropagation();PBrainDevMemes.toggleLike('${m.id}')">
            <span>${isLiked ? "♥" : "♡"}</span>
            <span>${count}</span>
          </button>
        </div>
      </article>`;
    }).join("");

    host.innerHTML = `
      <div class="meme-gallery-hero">
        <div>
          <div class="meme-hero-title">Dev Memes — Just for Fun</div>
          <div class="meme-hero-sub">${currentList.length} funny pictures • Tap any meme to zoom</div>
        </div>
        <button class="meme-shuffle-btn" type="button" onclick="PBrainDevMemes.shuffle()">↻ Shuffle</button>
      </div>
      <div class="meme-cat-bar">${chipsHtml}</div>
      <div class="meme-masonry-grid">${cardsHtml}</div>
    `;
  }

  return {
    CATEGORIES,
    MEMES,
    render,
    setCategory(id) { activeCategory = id; lightboxIndex = null; render(); },
    shuffle() { shuffleSeed += 1; render(); },
    openViewer(idx) { lightboxIndex = idx; updateLightbox(); },
    closeViewer,
    step,
    toggleLike(id) {
      if (liked.has(id)) liked.delete(id);
      else liked.add(id);
      saveLikes();
      render();
      if (lightboxIndex !== null) updateLightbox();
    },
    toggleActiveLike() {
      if (lightboxIndex === null || !currentList[lightboxIndex]) return;
      this.toggleLike(currentList[lightboxIndex].id);
    },
    handleImgError(img, src) {
      if (!img) return;
      if (!img.dataset.pbRetried) {
        img.dataset.pbRetried = "1";
        img.src = `${src}?retry=1`;
        return;
      }
      if (img.parentElement) img.parentElement.classList.add("is-broken");
    }
  };
})();
