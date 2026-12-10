// PBrain 3D Learning Lab — Interactive 3D Canvas Perspective Engine (Zero External Dependencies)
const PBrain3D = (() => {
  let activeSceneId = "computer_lab";
  let lang = "en";
  let yaw = 0.65, pitch = 0.45, zoom = 1.0;
  let actionActive = false;
  let animFrame = null;
  let t = 0;
  let dragging = false, lastX = 0, lastY = 0;

  function project(x, y, z, cx, cy, scale) {
    const cosY = Math.cos(yaw), sinY = Math.sin(yaw);
    const cosP = Math.cos(pitch), sinP = Math.sin(pitch);
    const x1 = x * cosY - z * sinY;
    const z1 = x * sinY + z * cosY;
    const y2 = y * cosP - z1 * sinP;
    const z2 = y * sinP + z1 * cosP;
    const persp = 520 / (520 + z2 * 1.15);
    return { x: cx + x1 * scale * persp, y: cy - y2 * scale * persp, z: z2, p: persp };
  }

  function drawBox3D(ctx, cx, cy, scale, bx, by, bz, w, h, d, fill, stroke) {
    const hw = w / 2, hh = h / 2, hd = d / 2;
    const pts = [
      [-hw,-hh,-hd],[hw,-hh,-hd],[hw,hh,-hd],[-hw,hh,-hd],
      [-hw,-hh,hd],[hw,-hh,hd],[hw,hh,hd],[-hw,hh,hd]
    ].map(([dx,dy,dz]) => project(bx+dx, by+dy, bz+dz, cx, cy, scale));
    const faces = [[0,1,2,3],[4,5,6,7],[0,1,5,4],[2,3,7,6],[0,3,7,4],[1,2,6,5]];
    faces.sort((a,b) => {
      const za = a.reduce((s,i)=>s+pts[i].z,0)/4;
      const zb = b.reduce((s,i)=>s+pts[i].z,0)/4;
      return zb - za;
    });
    faces.forEach((f, idx) => {
      ctx.beginPath();
      ctx.moveTo(pts[f[0]].x, pts[f[0]].y);
      f.slice(1).forEach(i => ctx.lineTo(pts[i].x, pts[i].y));
      ctx.closePath();
      ctx.fillStyle = fill;
      ctx.globalAlpha = idx >= 3 ? 0.9 : 0.65;
      ctx.fill();
      ctx.globalAlpha = 1;
      ctx.strokeStyle = stroke;
      ctx.lineWidth = 1.4;
      ctx.stroke();
    });
  }

  function drawNode3D(ctx, cx, cy, scale, x, y, z, r, fill, stroke, label) {
    const p = project(x, y, z, cx, cy, scale);
    const rad = Math.max(6, r * p.p * scale);
    ctx.beginPath(); ctx.arc(p.x, p.y, rad, 0, Math.PI * 2);
    ctx.fillStyle = fill; ctx.fill();
    ctx.strokeStyle = stroke; ctx.lineWidth = 2; ctx.stroke();
    if (label) {
      ctx.fillStyle = "#f8fafc"; ctx.font = "bold 11px sans-serif";
      ctx.textAlign = "center"; ctx.textBaseline = "middle";
      ctx.fillText(label, p.x, p.y);
    }
    return p;
  }

  function drawLine3D(ctx, p1, p2, color, width = 2) {
    ctx.beginPath(); ctx.moveTo(p1.x, p1.y); ctx.lineTo(p2.x, p2.y);
    ctx.strokeStyle = color; ctx.lineWidth = width; ctx.stroke();
  }

  function drawFrame() {
    const canvas = document.getElementById("threeDCanvas");
    if (!canvas) return;
    const rect = canvas.getBoundingClientRect();
    if (rect.width > 0 && (canvas.width !== Math.round(rect.width) || canvas.height !== Math.round(rect.height))) {
      canvas.width = Math.round(rect.width);
      canvas.height = Math.round(rect.height);
    }
    const ctx = canvas.getContext("2d");
    const W = canvas.width, H = canvas.height;
    const cx = W / 2, cy = H / 2 + 12, scale = Math.min(W, H) / 360 * zoom;

    ctx.fillStyle = "#0b1220"; ctx.fillRect(0, 0, W, H);
    // Floor Grid
    ctx.strokeStyle = "rgba(56, 189, 248, 0.12)"; ctx.lineWidth = 1;
    for (let g = -160; g <= 160; g += 40) {
      drawLine3D(ctx, project(g, -90, -160, cx, cy, scale), project(g, -90, 160, cx, cy, scale), "rgba(56,189,248,0.12)", 1);
      drawLine3D(ctx, project(-160, -90, g, cx, cy, scale), project(160, -90, g, cx, cy, scale), "rgba(56,189,248,0.12)", 1);
    }

    t += actionActive ? 0.055 : 0.025;

    if (activeSceneId === "computer_lab") {
      const lift = actionActive ? 42 : 0;
      drawBox3D(ctx, cx, cy, scale, -30, -55, 0, 130, 18, 100, "#1e3a8a", "#60a5fa"); // Motherboard
      drawBox3D(ctx, cx, cy, scale, -45, -20 + lift, -10, 48, 22, 48, "#2563eb", "#93c5fd"); // CPU
      drawBox3D(ctx, cx, cy, scale, 18, -22 + lift * 0.7, -20, 14, 34, 60, "#10b981", "#6ee7b7"); // RAM
      drawBox3D(ctx, cx, cy, scale, -25, -28 + lift * 0.5, 34, 80, 16, 26, "#7c3aed", "#c4b5fd"); // GPU
      drawBox3D(ctx, cx, cy, scale, 88, 15, 0, 16, 85, 110, "#0f172a", "#38bdf8"); // Monitor
      // Orbiting data signal
      const pBus = (t % 1);
      const sigX = -45 + pBus * 133;
      drawNode3D(ctx, cx, cy, scale, sigX, -10, 0, 7, "#22d3ee", "#ffffff", "");
    } else if (activeSceneId === "programming_viz") {
      // AST Gear + Call Stack + ALU Core
      const stackH = actionActive ? 4 : 3;
      for (let i = 0; i < stackH; i++) {
        drawBox3D(ctx, cx, cy, scale, -10, -50 + i * 28, 0, 68, 20, 56, "#4f46e5", "#a5b4fc");
      }
      drawNode3D(ctx, cx, cy, scale, -95, Math.sin(t) * 14, 15, 22, "#7c3aed", "#e9d5ff", "AST");
      drawNode3D(ctx, cx, cy, scale, 95, Math.cos(t) * 10, -15, 24, "#059669", "#a7f3d0", "ALU");
      drawLine3D(ctx, project(-75, 0, 15, cx, cy, scale), project(-10, 0, 0, cx, cy, scale), "#38bdf8", 2.5);
      drawLine3D(ctx, project(25, 0, 0, cx, cy, scale), project(72, 0, -15, cx, cy, scale), "#34d399", 2.5);
    } else if (activeSceneId === "ai_ml") {
      const layers = [-110, -35, 40, 115];
      const counts = [3, 4, 4, 2];
      const pts = [];
      layers.forEach((lx, li) => {
        const col = [];
        for (let k = 0; k < counts[li]; k++) {
          const ly = (k - (counts[li]-1)/2) * 38;
          col.push({ x: lx, y: ly, z: Math.sin(t + li + k) * 16 });
        }
        pts.push(col);
      });
      for (let li = 0; li < pts.length - 1; li++) {
        pts[li].forEach(a => pts[li+1].forEach(b => {
          drawLine3D(ctx, project(a.x,a.y,a.z,cx,cy,scale), project(b.x,b.y,b.z,cx,cy,scale), actionActive ? "rgba(244,63,94,0.45)" : "rgba(129,140,248,0.42)", 1.3);
        }));
      }
      pts.forEach((col, li) => col.forEach(n => {
        drawNode3D(ctx, cx, cy, scale, n.x, n.y, n.z, 10, li===0?"#0ea5e9":li===3?"#10b981":"#6366f1", "#ffffff", "");
      }));
      const pulseX = actionActive ? (115 - ((t * 50) % 230)) : (-110 + ((t * 50) % 230));
      drawNode3D(ctx, cx, cy, scale, pulseX, 0, 0, 7, actionActive ? "#f43f5e" : "#22d3ee", "#ffffff", "");
    } else if (activeSceneId === "cyber_security") {
      drawBox3D(ctx, cx, cy, scale, 0, 0, 0, 14, 120, 120, "rgba(14,165,233,0.45)", "#38bdf8"); // Firewall
      drawBox3D(ctx, cx, cy, scale, 95, 0, 0, 48, 86, 56, "#065f46", "#34d399"); // Vault Server
      const count = actionActive ? 6 : 3;
      for (let i = 0; i < count; i++) {
        const xThreat = -135 + ((t * 55 + i * 35) % 125);
        drawNode3D(ctx, cx, cy, scale, xThreat, (i - 1.5) * 26, 20, 8, "#e11d48", "#fecdd3", "!");
      }
      const xSafe = ((t * 45) % 90);
      drawNode3D(ctx, cx, cy, scale, xSafe, -15, -18, 9, "#10b981", "#d1fae5", "OK");
    } else if (activeSceneId === "networking") {
      const cPos = project(-115, -15, 25, cx, cy, scale);
      const dPos = project(-35, 55, -25, cx, cy, scale);
      const rPos = project(10, -10, 0, cx, cy, scale);
      const sPos = project(115, 18, -10, cx, cy, scale);
      drawLine3D(ctx, cPos, dPos, "#38bdf8", 2);
      drawLine3D(ctx, cPos, rPos, "#60a5fa", 2.5);
      drawLine3D(ctx, rPos, sPos, "#34d399", 3);
      drawNode3D(ctx, cx, cy, scale, -115, -15, 25, 16, "#2563eb", "#bfdbfe", "Client");
      drawNode3D(ctx, cx, cy, scale, -35, 55, -25, 15, "#7c3aed", "#ddd6fe", "DNS");
      drawNode3D(ctx, cx, cy, scale, 10, -10, 0, 19, "#0284c7", "#bae6fd", "Router");
      drawNode3D(ctx, cx, cy, scale, 115, 18, -10, 20, "#059669", "#a7f3d0", "Cloud");
      const prog = (t * 0.9) % 1;
      drawNode3D(ctx, cx, cy, scale, -115 + prog * 230, -15 + prog * 33, 25 - prog * 35, 7, "#facc15", "#ffffff", "");
    } else {
      // DSA BST + Sorting Bars
      const bst = [
        { k: "50", x: -45, y: 55, z: 0 }, { k: "30", x: -85, y: 10, z: 15 }, { k: "70", x: -5, y: 10, z: -15 },
        { k: "20", x: -108, y: -35, z: 25 }, { k: "40", x: -62, y: -35, z: 5 }, { k: "60", x: -24, y: -35, z: -5 }, { k: "80", x: 14, y: -35, z: -25 }
      ];
      const edges = [[0,1],[0,2],[1,3],[1,4],[2,5],[2,6]];
      edges.forEach(([u,v]) => drawLine3D(ctx, project(bst[u].x,bst[u].y,bst[u].z,cx,cy,scale), project(bst[v].x,bst[v].y,bst[v].z,cx,cy,scale), "#f59e0b", 2.4));
      const inOrder = [3,1,4,0,5,2,6];
      const activeIdx = inOrder[Math.floor(t * 1.4) % inOrder.length];
      bst.forEach((n, idx) => drawNode3D(ctx, cx, cy, scale, n.x, n.y, n.z, 13, idx===activeIdx ? "#059669" : "#d97706", "#ffffff", n.k));
      const bars = [24, 52, 34, 68, 44];
      bars.forEach((bh, i) => {
        const swap = Math.floor(t) % 5 === i ? 14 : 0;
        drawBox3D(ctx, cx, cy, scale, 58 + i * 20, -60 + (bh + swap)/2, 10, 13, bh + swap, 13, swap ? "#22d3ee" : "#10b981", "#ecfdf5");
      });
    }
    animFrame = requestAnimationFrame(drawFrame);
  }

  function renderUI() {
    const scene = THREE_D_SCENES.find(s => s.id === activeSceneId) || THREE_D_SCENES[0];
    document.getElementById("threeDSceneChips").innerHTML = THREE_D_SCENES.map(s =>
      `<button class="chip ${s.id === activeSceneId ? "active" : ""}" onclick="PBrain3D.selectScene('${s.id}')" type="button">${s.number}. ${lang === "kn" ? s.titleKn : s.titleEn}</button>`
    ).join("");

    document.getElementById("threeDHudBadge").textContent = `${scene.badge} • Drag to Orbit`;
    document.getElementById("threeDTitle").textContent = lang === "kn" ? scene.titleKn : scene.titleEn;
    document.getElementById("threeDDesc").textContent = lang === "kn" ? scene.descKn : scene.descEn;
    document.getElementById("threeDExplain").textContent = lang === "kn" ? scene.explainKn : scene.explainEn;
    document.getElementById("threeDLangBtn").textContent = lang === "en" ? "Switch to ಕನ್ನಡ" : "Switch to English";
    document.getElementById("threeDActionBtn").textContent = lang === "kn" ? scene.actionLabelKn : scene.actionLabelEn;
    document.getElementById("threeDActionBtn").className = actionActive ? "btn btn-emerald" : "btn btn-indigo";

    document.getElementById("threeDPresetChips").innerHTML = scene.presets.map((p, idx) =>
      `<button class="chip" onclick="PBrain3D.applyPreset(${idx})" type="button">${lang === "kn" ? p.labelKn : p.labelEn}</button>`
    ).join("");
  }

  function bindCanvas() {
    const canvas = document.getElementById("threeDCanvas");
    if (!canvas || canvas.dataset.bound) return;
    canvas.dataset.bound = "1";
    canvas.addEventListener("pointerdown", e => { dragging = true; lastX = e.clientX; lastY = e.clientY; });
    window.addEventListener("pointerup", () => { dragging = false; });
    canvas.addEventListener("pointermove", e => {
      if (!dragging) return;
      yaw += (e.clientX - lastX) * 0.01;
      pitch = Math.max(-1.1, Math.min(1.2, pitch + (e.clientY - lastY) * 0.01));
      lastX = e.clientX; lastY = e.clientY;
    });
  }

  return {
    init() { bindCanvas(); renderUI(); if (!animFrame) drawFrame(); },
    selectScene(id) {
      activeSceneId = id; actionActive = false;
      const s = THREE_D_SCENES.find(x => x.id === id);
      if (s && s.presets[0]) { yaw = s.presets[0].yaw; pitch = s.presets[0].pitch; zoom = s.presets[0].zoom; }
      renderUI();
    },
    applyPreset(idx) {
      const s = THREE_D_SCENES.find(x => x.id === activeSceneId);
      if (s && s.presets[idx]) { yaw = s.presets[idx].yaw; pitch = s.presets[idx].pitch; zoom = s.presets[idx].zoom; }
    },
    toggleAction() { actionActive = !actionActive; renderUI(); },
    toggleLang() { lang = lang === "en" ? "kn" : "en"; renderUI(); },
    setZoom(val) { zoom = parseFloat(val) || 1.0; },
    askAiAboutScene() {
      const s = THREE_D_SCENES.find(x => x.id === activeSceneId);
      if (window.openAiWithPrompt && s) window.openAiWithPrompt(`Explain how ${s.titleEn} works step by step.`);
    }
  };
})();
