/* PBrain Picture Memory Game — Web Companion (100% parity with Android MemoryGameRepository & MemoryMatchGameScreen) */
const PBrainMemory = (() => {
  const ASSET_BASE = "./assets/memory/";
  const STORAGE_KEY = "pbrain_memory_best_v1";

  const CATEGORIES = [
    { id: "all", label: "All Mix", badge: "ALL" },
    { id: "programming", label: "Programming", badge: "</>" },
    { id: "technology", label: "Technology", badge: "AI" },
    { id: "emojis", label: "Emojis", badge: ":)" },
    { id: "fruits", label: "Fruits", badge: "FR" },
    { id: "animals", label: "Animals", badge: "AN" },
    { id: "vehicles", label: "Vehicles", badge: "VH" },
    { id: "fun_objects", label: "Fun Objects", badge: "FN" }
  ];

  const DIFFICULTIES = [
    { id: "easy", label: "Easy", gridLabel: "4×3", cols: 4, rows: 3, pairs: 6, threeStarMoves: 9, twoStarMoves: 13 },
    { id: "medium", label: "Medium", gridLabel: "4×4", cols: 4, rows: 4, pairs: 8, threeStarMoves: 13, twoStarMoves: 18 },
    { id: "hard", label: "Hard", gridLabel: "4×6", cols: 4, rows: 6, pairs: 12, threeStarMoves: 20, twoStarMoves: 28 },
    { id: "expert", label: "Expert", gridLabel: "6×6", cols: 6, rows: 6, pairs: 18, threeStarMoves: 30, twoStarMoves: 42 }
  ];

  const ASSETS = [
    // PROGRAMMING (12)
    { id: "prog_laptop", label: "Coding Laptop", category: "programming", file: "mem_prog_laptop.jpg" },
    { id: "prog_java", label: "Java Cup", category: "programming", file: "mem_prog_java.jpg" },
    { id: "prog_python", label: "Python", category: "programming", file: "mem_prog_python.jpg" },
    { id: "prog_c", label: "C Language", category: "programming", file: "mem_prog_c.jpg" },
    { id: "prog_cpp", label: "C++", category: "programming", file: "mem_prog_cpp.jpg" },
    { id: "prog_linux", label: "Linux Tux", category: "programming", file: "mem_prog_linux.jpg" },
    { id: "prog_docker", label: "Docker Whale", category: "programming", file: "mem_prog_docker.jpg" },
    { id: "prog_git", label: "Git Branch", category: "programming", file: "mem_prog_git.jpg" },
    { id: "prog_terminal", label: "Terminal", category: "programming", file: "mem_prog_terminal.jpg" },
    { id: "prog_js", label: "JavaScript", category: "programming", file: "mem_prog_js.jpg" },
    { id: "prog_database", label: "Cloud DB", category: "programming", file: "mem_prog_database.jpg" },
    { id: "prog_server", label: "Cloud Server", category: "programming", file: "mem_prog_server.jpg" },

    // TECHNOLOGY (12)
    { id: "tech_robot", label: "AI Robot", category: "technology", file: "mem_tech_robot.jpg" },
    { id: "tech_windows", label: "Windows OS", category: "technology", file: "mem_tech_windows.jpg" },
    { id: "tech_headphones", label: "Headphones", category: "technology", file: "mem_tech_headphones.jpg" },
    { id: "tech_smartphone", label: "Smartphone", category: "technology", file: "mem_tech_smartphone.jpg" },
    { id: "tech_camera", label: "DSLR Camera", category: "technology", file: "mem_tech_camera.jpg" },
    { id: "tech_vr", label: "VR Headset", category: "technology", file: "mem_tech_vr.jpg" },
    { id: "tech_drone", label: "Quad Drone", category: "technology", file: "mem_tech_drone.jpg" },
    { id: "tech_chip", label: "CPU Chip", category: "technology", file: "mem_tech_chip.jpg" },
    { id: "tech_satellite", label: "Satellite", category: "technology", file: "mem_tech_satellite.jpg" },
    { id: "tech_atom", label: "Quantum Atom", category: "technology", file: "mem_tech_atom.jpg" },
    { id: "tech_hologram", label: "Hologram", category: "technology", file: "mem_tech_hologram.jpg" },
    { id: "tech_telescope", label: "Telescope", category: "technology", file: "mem_tech_telescope.jpg" },

    // EMOJIS (8)
    { id: "emoji_wink", label: "Wink Tongue", category: "emojis", file: "mem_emoji_wink.jpg" },
    { id: "emoji_laugh", label: "Laugh Tears", category: "emojis", file: "mem_emoji_laugh.jpg" },
    { id: "emoji_cool", label: "Cool Shades", category: "emojis", file: "mem_emoji_cool.jpg" },
    { id: "emoji_heart_eyes", label: "Heart Eyes", category: "emojis", file: "mem_emoji_heart_eyes.jpg" },
    { id: "emoji_think", label: "Thinking", category: "emojis", file: "mem_emoji_think.jpg" },
    { id: "emoji_kiss", label: "Kiss Heart", category: "emojis", file: "mem_emoji_kiss.jpg" },
    { id: "emoji_blush", label: "Warm Smile", category: "emojis", file: "mem_emoji_blush.jpg" },
    { id: "emoji_sleep", label: "Sleepy Zzz", category: "emojis", file: "mem_emoji_sleep.jpg" },

    // FRUITS (8)
    { id: "fruit_apple", label: "Red Apple", category: "fruits", file: "mem_fruit_apple.jpg" },
    { id: "fruit_banana", label: "Bananas", category: "fruits", file: "mem_fruit_banana.jpg" },
    { id: "fruit_orange", label: "Orange", category: "fruits", file: "mem_fruit_orange.jpg" },
    { id: "fruit_grapes", label: "Purple Grapes", category: "fruits", file: "mem_fruit_grapes.jpg" },
    { id: "fruit_watermelon", label: "Watermelon", category: "fruits", file: "mem_fruit_watermelon.jpg" },
    { id: "fruit_strawberry", label: "Strawberry", category: "fruits", file: "mem_fruit_strawberry.jpg" },
    { id: "fruit_pineapple", label: "Pineapple", category: "fruits", file: "mem_fruit_pineapple.jpg" },
    { id: "fruit_mango", label: "Golden Mango", category: "fruits", file: "mem_fruit_mango.jpg" },

    // ANIMALS (12)
    { id: "animal_kitten", label: "Cute Kitten", category: "animals", file: "mem_animal_kitten.jpg" },
    { id: "animal_puppy", label: "Happy Puppy", category: "animals", file: "mem_animal_puppy.jpg" },
    { id: "animal_panda", label: "Panda Bear", category: "animals", file: "mem_animal_panda.jpg" },
    { id: "animal_lion", label: "Lion Cub", category: "animals", file: "mem_animal_lion.jpg" },
    { id: "animal_elephant", label: "Elephant", category: "animals", file: "mem_animal_elephant.jpg" },
    { id: "animal_giraffe", label: "Giraffe", category: "animals", file: "mem_animal_giraffe.jpg" },
    { id: "animal_penguin", label: "Penguin", category: "animals", file: "mem_animal_penguin.jpg" },
    { id: "animal_tiger", label: "Tiger Cub", category: "animals", file: "mem_animal_tiger.jpg" },
    { id: "animal_rabbit", label: "White Bunny", category: "animals", file: "mem_animal_rabbit.jpg" },
    { id: "animal_frog", label: "Green Frog", category: "animals", file: "mem_animal_frog.jpg" },
    { id: "animal_sheep", label: "Fluffy Sheep", category: "animals", file: "mem_animal_sheep.jpg" },
    { id: "animal_cow", label: "Cute Cow", category: "animals", file: "mem_animal_cow.jpg" },

    // VEHICLES (12)
    { id: "vehicle_car", label: "Sports Car", category: "vehicles", file: "mem_vehicle_car.jpg" },
    { id: "vehicle_moto", label: "Motorcycle", category: "vehicles", file: "mem_vehicle_moto.jpg" },
    { id: "vehicle_bus", label: "School Bus", category: "vehicles", file: "mem_vehicle_bus.jpg" },
    { id: "vehicle_plane", label: "Airplane", category: "vehicles", file: "mem_vehicle_plane.jpg" },
    { id: "vehicle_rocket", label: "Space Rocket", category: "vehicles", file: "mem_vehicle_rocket.jpg" },
    { id: "vehicle_balloon", label: "Air Balloon", category: "vehicles", file: "mem_vehicle_balloon.jpg" },
    { id: "vehicle_bicycle", label: "Bicycle", category: "vehicles", file: "mem_vehicle_bicycle.jpg" },
    { id: "vehicle_train", label: "Steam Train", category: "vehicles", file: "mem_vehicle_train.jpg" },
    { id: "vehicle_ufo", label: "Cosmic UFO", category: "vehicles", file: "mem_vehicle_ufo.jpg" },
    { id: "vehicle_jet", label: "Fighter Jet", category: "vehicles", file: "mem_vehicle_jet.jpg" },
    { id: "vehicle_submarine", label: "Submarine", category: "vehicles", file: "mem_vehicle_submarine.jpg" },
    { id: "vehicle_bullet", label: "Bullet Train", category: "vehicles", file: "mem_vehicle_bullet.jpg" },

    // FUN OBJECTS (12)
    { id: "fun_controller", label: "Gamepad", category: "fun_objects", file: "mem_fun_controller.jpg" },
    { id: "fun_trophy", label: "Gold Trophy", category: "fun_objects", file: "mem_fun_trophy.jpg" },
    { id: "fun_lightbulb", label: "Lightbulb", category: "fun_objects", file: "mem_fun_lightbulb.jpg" },
    { id: "fun_gift", label: "Gift Box", category: "fun_objects", file: "mem_fun_gift.jpg" },
    { id: "fun_candy", label: "Swirl Candy", category: "fun_objects", file: "mem_fun_candy.jpg" },
    { id: "fun_crown", label: "Royal Crown", category: "fun_objects", file: "mem_fun_crown.jpg" },
    { id: "fun_potion", label: "Magic Potion", category: "fun_objects", file: "mem_fun_potion.jpg" },
    { id: "fun_key", label: "Golden Key", category: "fun_objects", file: "mem_fun_key.jpg" },
    { id: "fun_treasure", label: "Treasure Chest", category: "fun_objects", file: "mem_fun_treasure.jpg" },
    { id: "fun_compass", label: "Compass", category: "fun_objects", file: "mem_fun_compass.jpg" },
    { id: "fun_guitar", label: "Electric Guitar", category: "fun_objects", file: "mem_fun_guitar.jpg" },
    { id: "fun_dice", label: "Lucky Dice", category: "fun_objects", file: "mem_fun_dice.jpg" }
  ];

  // Runtime state
  let selectedCatId = "all";
  let selectedDiffId = "easy";
  let cards = [];
  let pureCount = 0;
  let bonusCount = 0;
  let firstIdx = null;
  let locked = false;
  let mismatchTimer = null;
  let moves = 0;
  let elapsedSeconds = 0;
  let timerId = null;
  let hasStarted = false;
  let isNewBest = false;
  let hostId = "mfMemoryHost";

  function escapeHtml(s) {
    return String(s).replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", "\"": "&quot;", "'": "&#39;" }[c]));
  }

  function shuffle(arr, rng = Math.random) {
    const a = arr.slice();
    for (let i = a.length - 1; i > 0; i--) {
      const j = Math.floor(rng() * (i + 1));
      [a[i], a[j]] = [a[j], a[i]];
    }
    return a;
  }

  function getCategory(id) {
    return CATEGORIES.find(c => c.id === id) || CATEGORIES[0];
  }

  function getDifficulty(id) {
    return DIFFICULTIES.find(d => d.id === id) || DIFFICULTIES[0];
  }

  function assetsFor(catId) {
    return catId === "all" ? ASSETS.slice() : ASSETS.filter(a => a.category === catId);
  }

  function loadBestMap() {
    try {
      if (typeof localStorage === "undefined") return {};
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? JSON.parse(raw) : {};
    } catch (_) {
      return {};
    }
  }

  function getBestMoves(catId, diffId) {
    const map = loadBestMap();
    const val = map[`${catId}_${diffId}`];
    return typeof val === "number" && val > 0 ? val : null;
  }

  function saveBestIfBetter(catId, diffId, moveCount) {
    const cur = getBestMoves(catId, diffId);
    if (cur === null || moveCount < cur) {
      const map = loadBestMap();
      map[`${catId}_${diffId}`] = moveCount;
      try {
        if (typeof localStorage !== "undefined") {
          localStorage.setItem(STORAGE_KEY, JSON.stringify(map));
        }
      } catch (_) {}
      return true;
    }
    return false;
  }

  function computeStars(diff, moveCount) {
    if (moveCount <= diff.threeStarMoves) return 3;
    if (moveCount <= diff.twoStarMoves) return 2;
    return 1;
  }

  function formatTime(secs) {
    const m = Math.floor(secs / 60);
    const s = secs % 60;
    return `${m}:${String(s).padStart(2, "0")}`;
  }

  function stopTimer() {
    if (timerId) {
      clearInterval(timerId);
      timerId = null;
    }
  }

  function stopMismatchTimer() {
    if (mismatchTimer) {
      clearTimeout(mismatchTimer);
      mismatchTimer = null;
    }
  }

  function startTimerIfNeeded() {
    if (hasStarted) return;
    hasStarted = true;
    stopTimer();
    timerId = setInterval(() => {
      if (isComplete()) {
        stopTimer();
        return;
      }
      elapsedSeconds += 1;
      const el = document.getElementById("memTimeStat");
      if (el) el.textContent = formatTime(elapsedSeconds);
    }, 1000);
  }

  function buildDeck(catId, diffId, rng = Math.random) {
    const diff = getDifficulty(diffId);
    const primary = shuffle(assetsFor(catId), rng);
    const chosenPrimary = primary.slice(0, diff.pairs);
    const bonusNeeded = Math.max(0, diff.pairs - chosenPrimary.length);
    let bonus = [];
    if (bonusNeeded > 0) {
      const used = new Set(chosenPrimary.map(a => a.id));
      bonus = shuffle(ASSETS.filter(a => !used.has(a.id)), rng).slice(0, bonusNeeded);
    }
    const chosen = [...chosenPrimary, ...bonus];
    const deck = shuffle([...chosen, ...chosen], rng).map((asset, idx) => ({
      uid: idx,
      asset,
      revealed: false,
      matched: false
    }));
    return { cards: deck, pureCategoryPairs: chosenPrimary.length, bonusPairs: bonus.length };
  }

  function isComplete() {
    return cards.length > 0 && cards.every(c => c.matched);
  }

  function newGame(catId = selectedCatId, diffId = selectedDiffId) {
    stopTimer();
    stopMismatchTimer();
    selectedCatId = catId;
    selectedDiffId = diffId;
    const deck = buildDeck(catId, diffId);
    cards = deck.cards;
    pureCount = deck.pureCategoryPairs;
    bonusCount = deck.bonusPairs;
    firstIdx = null;
    locked = false;
    moves = 0;
    elapsedSeconds = 0;
    hasStarted = false;
    isNewBest = false;
    render();
  }

  function updateCardDom(idx) {
    const btn = document.getElementById(`mem-card-${idx}`);
    if (!btn) return;
    const c = cards[idx];
    if (!c) return;
    btn.classList.toggle("is-flipped", c.revealed || c.matched);
    btn.classList.toggle("is-matched", c.matched);
    btn.disabled = c.matched;
    btn.setAttribute("aria-label", (c.revealed || c.matched) ? c.asset.label : "Hidden memory card");
  }

  function updateStatsDom() {
    const diff = getDifficulty(selectedDiffId);
    const matchedPairs = cards.filter(c => c.matched).length / 2;
    const best = getBestMoves(selectedCatId, selectedDiffId);
    const pEl = document.getElementById("memPairsStat");
    const mEl = document.getElementById("memMovesStat");
    const tEl = document.getElementById("memTimeStat");
    const bEl = document.getElementById("memBestStat");
    if (pEl) pEl.textContent = `${matchedPairs}/${diff.pairs}`;
    if (mEl) mEl.textContent = String(moves);
    if (tEl) tEl.textContent = formatTime(elapsedSeconds);
    if (bEl) bEl.textContent = best !== null ? String(best) : "—";
  }

  function flip(idx) {
    if (locked || isComplete()) return;
    const card = cards[idx];
    if (!card || card.matched || card.revealed) return;

    startTimerIfNeeded();
    card.revealed = true;
    updateCardDom(idx);

    if (firstIdx === null) {
      firstIdx = idx;
      return;
    }

    const a = firstIdx;
    const b = idx;
    moves += 1;

    if (cards[a].asset.id === cards[b].asset.id) {
      cards[a].matched = true;
      cards[b].matched = true;
      firstIdx = null;
      updateCardDom(a);
      updateCardDom(b);
      updateStatsDom();

      if (isComplete()) {
        stopTimer();
        isNewBest = saveBestIfBetter(selectedCatId, selectedDiffId, moves);
        if (typeof recordActivity === "function") {
          recordActivity(`Cleared Picture Memory (${getCategory(selectedCatId).label} · ${getDifficulty(selectedDiffId).label}) in ${moves} moves`);
        }
        setTimeout(() => render(), 380);
      }
    } else {
      locked = true;
      updateStatsDom();
      mismatchTimer = setTimeout(() => {
        if (cards[a]) cards[a].revealed = false;
        if (cards[b]) cards[b].revealed = false;
        firstIdx = null;
        locked = false;
        updateCardDom(a);
        updateCardDom(b);
      }, 760);
    }
  }

  function cardBackSvg() {
    return `
      <svg class="mem-back-svg" viewBox="0 0 100 100" aria-hidden="true">
        <circle cx="50" cy="50" r="36" fill="none" stroke="rgba(253,230,138,0.34)" stroke-width="1.6"/>
        <circle cx="50" cy="50" r="24" fill="none" stroke="rgba(196,181,253,0.26)" stroke-width="1.2"/>
        <line x1="50" y1="8" x2="50" y2="28" stroke="rgba(253,230,138,0.35)" stroke-width="1.3"/>
        <line x1="50" y1="72" x2="50" y2="92" stroke="rgba(253,230,138,0.35)" stroke-width="1.3"/>
        <line x1="8" y1="50" x2="28" y2="50" stroke="rgba(253,230,138,0.35)" stroke-width="1.3"/>
        <line x1="72" y1="50" x2="92" y2="50" stroke="rgba(253,230,138,0.35)" stroke-width="1.3"/>
        <line x1="20" y1="20" x2="34" y2="34" stroke="rgba(253,230,138,0.26)" stroke-width="1.1"/>
        <line x1="66" y1="66" x2="80" y2="80" stroke="rgba(253,230,138,0.26)" stroke-width="1.1"/>
        <line x1="80" y1="20" x2="66" y2="34" stroke="rgba(253,230,138,0.26)" stroke-width="1.1"/>
        <line x1="34" y1="66" x2="20" y2="80" stroke="rgba(253,230,138,0.26)" stroke-width="1.1"/>
        <circle cx="15" cy="15" r="2.2" fill="rgba(253,230,138,0.6)"/>
        <circle cx="85" cy="15" r="2.2" fill="rgba(253,230,138,0.6)"/>
        <circle cx="15" cy="85" r="2.2" fill="rgba(253,230,138,0.6)"/>
        <circle cx="85" cy="85" r="2.2" fill="rgba(253,230,138,0.6)"/>
      </svg>
      <span class="mem-back-crest">PB</span>
    `;
  }

  function render(targetId) {
    if (targetId) hostId = targetId;
    if (typeof document === "undefined") return;
    const host = document.getElementById(hostId);
    if (!host) return;
    if (!cards.length) {
      const deck = buildDeck(selectedCatId, selectedDiffId);
      cards = deck.cards;
      pureCount = deck.pureCategoryPairs;
      bonusCount = deck.bonusPairs;
    }

    const cat = getCategory(selectedCatId);
    const diff = getDifficulty(selectedDiffId);
    const diffIdx = DIFFICULTIES.findIndex(d => d.id === diff.id);
    const nextDiff = diffIdx >= 0 && diffIdx < DIFFICULTIES.length - 1 ? DIFFICULTIES[diffIdx + 1] : null;
    const matchedPairs = cards.filter(c => c.matched).length / 2;
    const won = isComplete();
    const stars = computeStars(diff, moves);
    const best = getBestMoves(selectedCatId, selectedDiffId);

    const catChipsHtml = CATEGORIES.map(c => {
      const count = assetsFor(c.id).length;
      const active = c.id === selectedCatId ? "active" : "";
      return `<button type="button" class="mem-cat-chip ${active}" onclick="PBrainMemory.setCategory('${c.id}')">
        <span class="mem-cat-badge">${escapeHtml(c.badge)}</span>
        <span>${escapeHtml(c.label)} (${count})</span>
      </button>`;
    }).join("");

    const diffPillsHtml = DIFFICULTIES.map(d => {
      const active = d.id === selectedDiffId ? "active" : "";
      return `<button type="button" class="mem-diff-pill ${active}" onclick="PBrainMemory.setDifficulty('${d.id}')">
        <strong>${escapeHtml(d.label)}</strong>
        <span>${d.gridLabel} · ${d.pairs}p</span>
      </button>`;
    }).join("");

    const cardsHtml = cards.map((c, idx) => {
      const flipped = c.revealed || c.matched ? "is-flipped" : "";
      const matched = c.matched ? "is-matched" : "";
      return `<button type="button" id="mem-card-${idx}" class="mem-flip-card ${flipped} ${matched}" onclick="PBrainMemory.flip(${idx})" aria-label="${(c.revealed || c.matched) ? escapeHtml(c.asset.label) : "Hidden memory card"}" ${c.matched ? "disabled" : ""}>
        <span class="mem-flip-inner">
          <span class="mem-face mem-back">${cardBackSvg()}</span>
          <span class="mem-face mem-front">
            <img src="${ASSET_BASE}${escapeHtml(c.asset.file)}" alt="${escapeHtml(c.asset.label)}" loading="eager" decoding="async" />
            <span class="mem-check-badge" aria-hidden="true">✓</span>
          </span>
        </span>
      </button>`;
    }).join("");

    const victoryHtml = won ? `
      <div class="mem-victory" role="status">
        <div class="mem-victory-stars">${[0, 1, 2].map(i => `<span class="mem-star ${i < stars ? "filled" : ""}">★</span>`).join("")}</div>
        <div class="mem-victory-title">${isNewBest ? "New Best Score!" : "Board Cleared!"}</div>
        <div class="mem-victory-sub">All ${diff.pairs} pairs matched in <strong>${moves}</strong> moves (${formatTime(elapsedSeconds)})</div>
        <div class="mem-victory-actions">
          <button type="button" class="btn btn-outline mem-btn-light" onclick="PBrainMemory.newGame()">Play Again</button>
          ${nextDiff ? `<button type="button" class="btn mem-btn-gold" onclick="PBrainMemory.setDifficulty('${nextDiff.id}')">Next: ${escapeHtml(nextDiff.label)}</button>` : ""}
        </div>
      </div>
    ` : "";

    const bonusNoticeHtml = bonusCount > 0 ? `
      <div class="mem-bonus-note">${pureCount} ${escapeHtml(cat.label)} + ${bonusCount} Bonus picture pairs to fill ${diff.gridLabel}!</div>
    ` : "";

    host.innerHTML = `
      <div class="card mem-shell">
        <div class="mem-banner">
          <div>
            <div class="mem-banner-eyebrow">
              <span class="mem-pill-tag">PBRAIN MATCH</span>
              <span class="mem-card-count">${ASSETS.length} Cards</span>
            </div>
            <div class="mem-banner-title">Picture Memory Game</div>
            <div class="mem-banner-sub">Flip &amp; match identical picture pairs across 7 themes</div>
          </div>
          <button type="button" class="mem-shuffle-btn" onclick="PBrainMemory.newGame()" title="Shuffle New Game" aria-label="Shuffle New Game">↻</button>
        </div>

        <div class="mem-stats-row">
          <div class="mem-stat stat-green"><span>PAIRS</span><strong id="memPairsStat">${matchedPairs}/${diff.pairs}</strong></div>
          <div class="mem-stat stat-indigo"><span>MOVES</span><strong id="memMovesStat">${moves}</strong></div>
          <div class="mem-stat stat-amber"><span>TIME</span><strong id="memTimeStat">${formatTime(elapsedSeconds)}</strong></div>
          <div class="mem-stat stat-purple"><span>BEST</span><strong id="memBestStat">${best !== null ? best : "—"}</strong></div>
        </div>

        <div class="mem-section-label">CATEGORY</div>
        <div class="mem-cat-strip">${catChipsHtml}</div>

        <div class="mem-section-label">DIFFICULTY</div>
        <div class="mem-diff-row">${diffPillsHtml}</div>

        ${bonusNoticeHtml}
        ${victoryHtml}

        <div class="mem-board-wrap">
          <div class="mem-board mem-cols-${diff.cols}" data-difficulty="${diff.id}" data-category="${cat.id}">
            ${cardsHtml}
          </div>
        </div>

        <div class="mem-footer-row">
          <span class="section-sub">${won ? "Tap New Deal to shuffle a fresh deck" : "Tap any two cards to reveal and match a pair"}</span>
          <button type="button" class="btn btn-outline btn-sm" onclick="PBrainMemory.newGame()">↻ New Deal</button>
        </div>
      </div>
    `;
  }

  return {
    CATEGORIES,
    DIFFICULTIES,
    ASSETS,
    ASSET_BASE,
    assetsFor,
    buildDeck,
    computeStars,
    render,
    flip,
    newGame,
    setCategory(id) { newGame(id, selectedDiffId); },
    setDifficulty(id) { newGame(selectedCatId, id); },
    getState() {
      return {
        category: selectedCatId,
        difficulty: selectedDiffId,
        cards: cards.slice(),
        moves,
        elapsedSeconds,
        locked,
        pureCount,
        bonusCount,
        isComplete: isComplete()
      };
    }
  };
})();

if (typeof module !== "undefined" && module.exports) {
  module.exports = PBrainMemory;
}
