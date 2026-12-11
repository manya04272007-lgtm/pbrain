import * as THREE from '../vendor/three.module.min.js';
import {
  createBrushedMetalRoughnessTexture,
  createContactShadow,
  createScreenCodeTexture,
  createStudioStage,
  makeFloatingTag
} from '../scene_utils.js';

export function createScene() {
  const group = new THREE.Group();
  group.add(createStudioStage('#38bdf8'));

  const roughTex = createBrushedMetalRoughnessTexture();
  const metalMat = new THREE.MeshStandardMaterial({
    color: 0x334155,
    roughness: 0.32,
    metalness: 0.85,
    roughnessMap: roughTex
  });
  const darkChassisMat = new THREE.MeshStandardMaterial({
    color: 0x111827,
    roughness: 0.55,
    metalness: 0.45
  });
  const deskTopMat = new THREE.MeshStandardMaterial({
    color: 0x1e293b,
    roughness: 0.42,
    metalness: 0.18
  });

  // Composite Workstation Desk (bottom-center flush with ground)
  const deskGroup = new THREE.Group();
  deskGroup.add(createContactShadow(2.9, 0.5));

  const tableSlab = new THREE.Mesh(new THREE.BoxGeometry(4.4, 0.1, 2.0), deskTopMat);
  tableSlab.position.y = 1.05;
  tableSlab.castShadow = true;
  tableSlab.receiveShadow = true;
  deskGroup.add(tableSlab);

  const trimBezel = new THREE.Mesh(
    new THREE.BoxGeometry(4.44, 0.04, 2.04),
    new THREE.MeshStandardMaterial({ color: 0x2563eb, emissive: 0x1d4ed8, emissiveIntensity: 0.35, roughness: 0.3, metalness: 0.6 })
  );
  trimBezel.position.y = 1.01;
  deskGroup.add(trimBezel);

  [[-1.95, -0.78], [1.95, -0.78], [-1.95, 0.78], [1.95, 0.78]].forEach(([lx, lz]) => {
    const leg = new THREE.Mesh(new THREE.CylinderGeometry(0.05, 0.06, 1.02, 12), metalMat);
    leg.position.set(lx, 0.51, lz);
    leg.castShadow = true;
    deskGroup.add(leg);
    const foot = new THREE.Mesh(new THREE.CylinderGeometry(0.09, 0.1, 0.04, 12), darkChassisMat);
    foot.position.set(lx, 0.02, lz);
    deskGroup.add(foot);
  });
  group.add(deskGroup);

  // Curved Ultrawide Monitor (5-part composite)
  const monitorGroup = new THREE.Group();
  monitorGroup.position.set(-0.55, 1.1, -0.35);
  const standBase = new THREE.Mesh(new THREE.CylinderGeometry(0.28, 0.34, 0.04, 24), metalMat);
  standBase.position.y = 0.02;
  const standArm = new THREE.Mesh(new THREE.BoxGeometry(0.1, 0.48, 0.08), metalMat);
  standArm.position.set(0, 0.25, -0.08);
  const bezel = new THREE.Mesh(new THREE.BoxGeometry(2.1, 1.12, 0.07), darkChassisMat);
  bezel.position.set(0, 0.85, 0);
  bezel.castShadow = true;

  const screenTex = createScreenCodeTexture(
    [
      'CPU: 8-Core @ 4.6 GHz',
      'RAM: 16 GB DDR5 Active',
      'GPU: WebGL PBR Engine',
      'BUS: PCIe 4.0 x16 Live'
    ],
    '#38bdf8',
    'PBRAIN SYSTEM LAB'
  );
  const screenMesh = new THREE.Mesh(
    new THREE.PlaneGeometry(1.98, 1.0),
    new THREE.MeshStandardMaterial({
      map: screenTex,
      emissiveMap: screenTex,
      emissive: 0xffffff,
      emissiveIntensity: 0.42,
      roughness: 0.2,
      metalness: 0.05
    })
  );
  screenMesh.position.set(0, 0.85, 0.038);
  monitorGroup.add(standBase, standArm, bezel, screenMesh);
  group.add(monitorGroup);

  // Mechanical Keyboard via InstancedMesh keycaps
  const kbGroup = new THREE.Group();
  kbGroup.position.set(-0.6, 1.1, 0.36);
  const kbBase = new THREE.Mesh(new THREE.BoxGeometry(1.32, 0.04, 0.46), darkChassisMat);
  kbBase.position.y = 0.02;
  kbGroup.add(kbBase);

  const keyGeo = new THREE.BoxGeometry(0.065, 0.024, 0.065);
  const keyMat = new THREE.MeshStandardMaterial({ color: 0xe2e8f0, roughness: 0.4, metalness: 0.2 });
  const cols = 14;
  const rows = 4;
  const keyInst = new THREE.InstancedMesh(keyGeo, keyMat, cols * rows);
  const dummy = new THREE.Object3D();
  let kIdx = 0;
  for (let r = 0; r < rows; r++) {
    for (let c = 0; c < cols; c++) {
      dummy.position.set(-0.56 + c * 0.086, 0.052, -0.14 + r * 0.09);
      dummy.updateMatrix();
      keyInst.setMatrixAt(kIdx++, dummy.matrix);
    }
  }
  keyInst.instanceMatrix.needsUpdate = true;
  kbGroup.add(keyInst);
  group.add(kbGroup);

  // Mouse + Pad
  const mousePad = new THREE.Mesh(
    new THREE.BoxGeometry(0.56, 0.012, 0.46),
    new THREE.MeshStandardMaterial({ color: 0x0f172a, roughness: 0.85 })
  );
  mousePad.position.set(0.45, 1.106, 0.36);
  const mouseBody = new THREE.Mesh(
    new THREE.SphereGeometry(0.085, 16, 12),
    new THREE.MeshStandardMaterial({ color: 0x3b82f6, roughness: 0.28, metalness: 0.35 })
  );
  mouseBody.scale.set(0.75, 0.48, 1.25);
  mouseBody.position.set(0.45, 1.14, 0.36);
  group.add(mousePad, mouseBody);

  // Cutaway PC Tower (8-part composite with animated CPU & GPU fans + Exploded Inspection mode)
  const towerGroup = new THREE.Group();
  towerGroup.position.set(1.38, 1.1, -0.05);

  const towerFrame = new THREE.Mesh(new THREE.BoxGeometry(0.86, 1.38, 1.16), darkChassisMat);
  towerFrame.position.y = 0.69;
  towerFrame.castShadow = true;
  towerGroup.add(towerFrame);

  const moboMat = new THREE.MeshStandardMaterial({ color: 0x0f3b2e, roughness: 0.5, metalness: 0.25 });
  const motherboard = new THREE.Mesh(new THREE.BoxGeometry(0.05, 1.06, 0.92), moboMat);
  motherboard.position.set(0.24, 0.72, 0);
  towerGroup.add(motherboard);

  // Glass Cutaway Side Panel (slides outward on explode)
  const glassPanel = new THREE.Mesh(
    new THREE.BoxGeometry(0.025, 1.24, 1.04),
    new THREE.MeshStandardMaterial({
      color: 0x93c5fd,
      transparent: true,
      opacity: 0.2,
      roughness: 0.08,
      metalness: 0.1
    })
  );
  glassPanel.position.set(-0.44, 0.69, 0);
  towerGroup.add(glassPanel);

  // CPU Package + Cooler + Spinning Fan
  const cpuAssembly = new THREE.Group();
  cpuAssembly.position.set(0.14, 0.92, -0.14);
  const cpuHeatspreader = new THREE.Mesh(
    new THREE.BoxGeometry(0.06, 0.22, 0.22),
    new THREE.MeshStandardMaterial({ color: 0xcbd5e1, roughness: 0.22, metalness: 0.9 })
  );
  const cpuFanHub = new THREE.Group();
  cpuFanHub.position.set(-0.06, 0, 0);
  const hubCore = new THREE.Mesh(
    new THREE.CylinderGeometry(0.04, 0.04, 0.03, 16),
    new THREE.MeshStandardMaterial({ color: 0x38bdf8, emissive: 0x0284c7, emissiveIntensity: 0.7 })
  );
  hubCore.rotation.z = Math.PI / 2;
  cpuFanHub.add(hubCore);
  const bladeMat = new THREE.MeshStandardMaterial({ color: 0x60a5fa, roughness: 0.3, metalness: 0.5 });
  for (let b = 0; b < 6; b++) {
    const blade = new THREE.Mesh(new THREE.BoxGeometry(0.015, 0.09, 0.025), bladeMat);
    const angle = (b / 6) * Math.PI * 2;
    blade.position.set(0, Math.cos(angle) * 0.065, Math.sin(angle) * 0.065);
    blade.rotation.x = angle + 0.4;
    cpuFanHub.add(blade);
  }
  cpuAssembly.add(cpuHeatspreader, cpuFanHub);
  towerGroup.add(cpuAssembly);

  // Dual RAM Modules
  const ramAssembly = new THREE.Group();
  ramAssembly.position.set(0.15, 0.92, 0.19);
  const ramStickMat = new THREE.MeshStandardMaterial({
    color: 0xa855f7,
    emissive: 0x7e22ce,
    emissiveIntensity: 0.65,
    roughness: 0.28,
    metalness: 0.6
  });
  [0, 0.08].forEach((zOff) => {
    const stick = new THREE.Mesh(new THREE.BoxGeometry(0.08, 0.34, 0.028), ramStickMat);
    stick.position.z = zOff;
    ramAssembly.add(stick);
  });
  towerGroup.add(ramAssembly);

  // GPU Card + Spinning Fan
  const gpuAssembly = new THREE.Group();
  gpuAssembly.position.set(0.04, 0.54, 0.02);
  const gpuBody = new THREE.Mesh(
    new THREE.BoxGeometry(0.32, 0.1, 0.66),
    new THREE.MeshStandardMaterial({ color: 0x1e293b, roughness: 0.35, metalness: 0.78 })
  );
  const gpuAccent = new THREE.Mesh(
    new THREE.BoxGeometry(0.33, 0.02, 0.64),
    new THREE.MeshStandardMaterial({ color: 0x10b981, emissive: 0x059669, emissiveIntensity: 0.8 })
  );
  gpuAccent.position.y = 0.045;
  const gpuFan = new THREE.Mesh(
    new THREE.CylinderGeometry(0.1, 0.1, 0.02, 12),
    new THREE.MeshStandardMaterial({ color: 0x34d399, roughness: 0.3, metalness: 0.5 })
  );
  gpuFan.position.set(0, -0.055, -0.14);
  gpuAssembly.add(gpuBody, gpuAccent, gpuFan);
  towerGroup.add(gpuAssembly);

  // NVMe SSD
  const ssdMesh = new THREE.Mesh(
    new THREE.BoxGeometry(0.03, 0.12, 0.32),
    new THREE.MeshStandardMaterial({ color: 0xf59e0b, roughness: 0.3, metalness: 0.7 })
  );
  ssdMesh.position.set(0.2, 0.34, -0.18);
  towerGroup.add(ssdMesh);

  // Data Bus Conduit connecting Monitor <-> Tower
  const busCurve = new THREE.CatmullRomCurve3([
    new THREE.Vector3(1.15, 1.65, -0.1),
    new THREE.Vector3(0.55, 1.32, -0.25),
    new THREE.Vector3(0.1, 1.45, -0.35),
    new THREE.Vector3(-0.45, 1.75, -0.35)
  ]);
  const busTube = new THREE.Mesh(
    new THREE.TubeGeometry(busCurve, 28, 0.022, 8, false),
    new THREE.MeshStandardMaterial({
      color: 0x38bdf8,
      emissive: 0x0284c7,
      emissiveIntensity: 0.6,
      transparent: true,
      opacity: 0.75
    })
  );
  group.add(busTube);

  // Animated Data Pulses along the bus
  const pulses = [];
  const pulseGeo = new THREE.SphereGeometry(0.055, 12, 12);
  const pulseMat = new THREE.MeshStandardMaterial({
    color: 0xfef08a,
    emissive: 0xfacc15,
    emissiveIntensity: 1.5
  });
  for (let i = 0; i < 4; i++) {
    const p = new THREE.Mesh(pulseGeo, pulseMat);
    group.add(p);
    pulses.push({ mesh: p, offset: i / 4 });
  }

  // Labels
  const cpuTag = makeFloatingTag('CPU + Cooler', '#0f172a', '#38bdf8');
  cpuTag.position.set(1.38, 2.38, -0.25);
  const ramTag = makeFloatingTag('RAM + GPU Bus', '#0f172a', '#a855f7');
  ramTag.position.set(1.38, 1.75, 0.58);
  const monTag = makeFloatingTag('Display & I/O', '#0f172a', '#10b981');
  monTag.position.set(-0.55, 2.68, -0.35);
  group.add(cpuTag, ramTag, monTag);

  group.add(towerGroup);

  let exploded = false;
  let busBoost = 1.0;

  return {
    title: '3D Computer Lab',
    fogColor: 0x0b1220,
    defaultCamera: { position: [4.2, 3.4, 5.2], target: [0.3, 1.45, -0.05] },
    presets: [
      { position: [4.2, 3.4, 5.2], target: [0.3, 1.45, -0.05] },
      { position: [0.25, 2.15, 1.65], target: [1.38, 1.85, 0.0] },
      { position: [-1.1, 2.3, 2.5], target: [-0.55, 1.75, -0.2] }
    ],
    group,
    onAction(actionId) {
      if (actionId === 'toggle_exploded') {
        exploded = !exploded;
      } else if (actionId === 'pulse_bus') {
        busBoost = busBoost > 1.5 ? 1.0 : 2.6;
      }
    },
    update(dt, t) {
      cpuFanHub.rotation.x += dt * 7.5 * busBoost;
      gpuFan.rotation.y += dt * 9.0 * busBoost;

      const targetGlassX = exploded ? -0.98 : -0.44;
      const targetCpuX = exploded ? -0.18 : 0.14;
      const targetRamX = exploded ? -0.05 : 0.15;
      const targetGpuX = exploded ? -0.25 : 0.04;
      const lerpFactor = 1 - Math.exp(-6 * dt);

      glassPanel.position.x = THREE.MathUtils.lerp(glassPanel.position.x, targetGlassX, lerpFactor);
      cpuAssembly.position.x = THREE.MathUtils.lerp(cpuAssembly.position.x, targetCpuX, lerpFactor);
      ramAssembly.position.x = THREE.MathUtils.lerp(ramAssembly.position.x, targetRamX, lerpFactor);
      gpuAssembly.position.x = THREE.MathUtils.lerp(gpuAssembly.position.x, targetGpuX, lerpFactor);

      pulses.forEach((item) => {
        const u = (t * 0.32 * busBoost + item.offset) % 1;
        busCurve.getPointAt(u, item.mesh.position);
      });
    }
  };
}
