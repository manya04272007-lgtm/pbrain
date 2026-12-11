import * as THREE from '../vendor/three.module.min.js';
import {
  createContactShadow,
  createScreenCodeTexture,
  createStudioStage,
  makeFloatingTag
} from '../scene_utils.js';

function createGearMesh(radius, teeth, thickness, mat) {
  const shape = new THREE.Shape();
  const outer = radius + 0.12;
  const inner = radius;
  const steps = teeth * 2;
  for (let i = 0; i <= steps; i++) {
    const angle = (i / steps) * Math.PI * 2;
    const r = i % 2 === 0 ? outer : inner;
    const x = Math.cos(angle) * r;
    const y = Math.sin(angle) * r;
    if (i === 0) shape.moveTo(x, y);
    else shape.lineTo(x, y);
  }
  const hole = new THREE.Path();
  hole.absarc(0, 0, radius * 0.35, 0, Math.PI * 2, true);
  shape.holes.push(hole);

  const geo = new THREE.ExtrudeGeometry(shape, {
    depth: thickness,
    bevelEnabled: true,
    bevelSegments: 2,
    steps: 1,
    bevelSize: 0.025,
    bevelThickness: 0.025
  });
  geo.center();
  const mesh = new THREE.Mesh(geo, mat);
  mesh.castShadow = true;
  return mesh;
}

export function createScene() {
  const group = new THREE.Group();
  group.add(createStudioStage('#a855f7'));

  const basePlinthMat = new THREE.MeshStandardMaterial({ color: 0x1e293b, roughness: 0.4, metalness: 0.65 });
  const stageBase = new THREE.Mesh(new THREE.BoxGeometry(6.8, 0.18, 2.6), basePlinthMat);
  stageBase.position.y = 0.09;
  stageBase.receiveShadow = true;
  group.add(stageBase);
  group.add(createContactShadow(3.6, 0.45));

  // 1. Source Code Terminal Slab (Left)
  const codeGroup = new THREE.Group();
  codeGroup.position.set(-2.35, 0.18, 0);
  const codeStand = new THREE.Mesh(new THREE.BoxGeometry(1.4, 1.5, 0.24), basePlinthMat);
  codeStand.position.y = 0.85;
  codeStand.castShadow = true;
  const codeTex = createScreenCodeTexture(
    [
      'int sum = 0;',
      'for (int i=1; i<=3; i++) {',
      '  sum = sum + i;',
      '} // Output: 6'
    ],
    '#c084fc',
    'SOURCE CODE'
  );
  const codeScreen = new THREE.Mesh(
    new THREE.PlaneGeometry(1.28, 0.92),
    new THREE.MeshStandardMaterial({
      map: codeTex,
      emissiveMap: codeTex,
      emissive: 0xffffff,
      emissiveIntensity: 0.45,
      roughness: 0.2
    })
  );
  codeScreen.position.set(0, 0.92, 0.13);
  codeGroup.add(codeStand, codeScreen);
  group.add(codeGroup);

  // 2. Compiler AST Gear Tower (Center-Left)
  const compilerGroup = new THREE.Group();
  compilerGroup.position.set(-0.75, 0.18, 0);
  const pillar = new THREE.Mesh(new THREE.CylinderGeometry(0.16, 0.22, 1.45, 16), basePlinthMat);
  pillar.position.y = 0.725;
  const gearA = createGearMesh(
    0.42,
    10,
    0.12,
    new THREE.MeshStandardMaterial({ color: 0x3b82f6, roughness: 0.28, metalness: 0.75 })
  );
  gearA.position.set(-0.18, 1.05, 0.24);
  const gearB = createGearMesh(
    0.32,
    8,
    0.12,
    new THREE.MeshStandardMaterial({ color: 0xa855f7, roughness: 0.28, metalness: 0.75 })
  );
  gearB.position.set(0.32, 0.62, 0.24);
  compilerGroup.add(pillar, gearA, gearB);
  group.add(compilerGroup);

  // 3. Call Stack & Memory Rack (Center-Right)
  const stackGroup = new THREE.Group();
  stackGroup.position.set(0.85, 0.18, 0);
  const rackFrame = new THREE.Mesh(
    new THREE.BoxGeometry(1.18, 1.9, 0.92),
    new THREE.MeshStandardMaterial({
      color: 0x38bdf8,
      transparent: true,
      opacity: 0.15,
      roughness: 0.15,
      metalness: 0.3
    })
  );
  rackFrame.position.y = 0.95;
  stackGroup.add(rackFrame);

  const stackBlocks = [];
  const blockColors = [0x22c55e, 0x3b82f6, 0xa855f7, 0xf59e0b];
  for (let i = 0; i < 4; i++) {
    const blk = new THREE.Mesh(
      new THREE.BoxGeometry(0.88, 0.28, 0.68),
      new THREE.MeshStandardMaterial({
        color: blockColors[i],
        emissive: blockColors[i],
        emissiveIntensity: 0.25,
        roughness: 0.3,
        metalness: 0.4
      })
    );
    blk.position.set(0, 0.25 + i * 0.38, 0);
    blk.castShadow = true;
    stackGroup.add(blk);
    stackBlocks.push(blk);
  }
  group.add(stackGroup);

  // 4. CPU ALU Execution Core (Right)
  const aluGroup = new THREE.Group();
  aluGroup.position.set(2.45, 0.18, 0);
  const pedestal = new THREE.Mesh(new THREE.CylinderGeometry(0.42, 0.52, 0.35, 20), basePlinthMat);
  pedestal.position.y = 0.175;
  const aluCore = new THREE.Mesh(
    new THREE.OctahedronGeometry(0.45, 0),
    new THREE.MeshStandardMaterial({
      color: 0x10b981,
      emissive: 0x059669,
      emissiveIntensity: 0.65,
      roughness: 0.2,
      metalness: 0.75
    })
  );
  aluCore.position.y = 1.05;
  const haloRing = new THREE.Mesh(
    new THREE.TorusGeometry(0.68, 0.035, 12, 40),
    new THREE.MeshStandardMaterial({ color: 0x34d399, emissive: 0x10b981, emissiveIntensity: 0.8 })
  );
  haloRing.position.y = 1.05;
  aluGroup.add(pedestal, aluCore, haloRing);
  group.add(aluGroup);

  // Data Flow Conduit Curve across all 4 stages
  const flowCurve = new THREE.CatmullRomCurve3([
    new THREE.Vector3(-2.35, 1.15, 0.2),
    new THREE.Vector3(-0.75, 1.25, 0.25),
    new THREE.Vector3(0.85, 1.45, 0.2),
    new THREE.Vector3(2.45, 1.23, 0.0)
  ]);
  const pipeMesh = new THREE.Mesh(
    new THREE.TubeGeometry(flowCurve, 44, 0.026, 8, false),
    new THREE.MeshStandardMaterial({ color: 0xc084fc, emissive: 0x9333ea, emissiveIntensity: 0.55 })
  );
  group.add(pipeMesh);

  const tokens = [];
  const tokenGeo = new THREE.SphereGeometry(0.075, 14, 14);
  const tokenMat = new THREE.MeshStandardMaterial({
    color: 0xfef08a,
    emissive: 0xfacc15,
    emissiveIntensity: 1.4
  });
  for (let i = 0; i < 4; i++) {
    const m = new THREE.Mesh(tokenGeo, tokenMat);
    group.add(m);
    tokens.push({ mesh: m, phase: i * 0.25 });
  }

  // Labels
  const tag1 = makeFloatingTag('1. Code & AST', '#0f172a', '#c084fc');
  tag1.position.set(-1.55, 2.15, 0);
  const tag2 = makeFloatingTag('2. Call Stack', '#0f172a', '#38bdf8');
  tag2.position.set(0.85, 2.38, 0);
  const tag3 = makeFloatingTag('3. CPU ALU Core', '#0f172a', '#10b981');
  tag3.position.set(2.45, 2.25, 0);
  group.add(tag1, tag2, tag3);

  let stepSpeed = 1.0;
  let stackFocus = false;

  return {
    title: '3D Programming Visualization',
    fogColor: 0x0b1022,
    defaultCamera: { position: [0.2, 3.3, 6.4], target: [0.05, 1.05, 0] },
    presets: [
      { position: [0.2, 3.3, 6.4], target: [0.05, 1.05, 0] },
      { position: [0.85, 1.9, 3.1], target: [0.85, 1.15, 0] },
      { position: [3.2, 2.2, 2.8], target: [2.35, 1.15, 0] }
    ],
    group,
    onAction(actionId) {
      if (actionId === 'step_speed') {
        stepSpeed = stepSpeed > 1.5 ? 1.0 : 2.5;
      } else if (actionId === 'pulse_stack') {
        stackFocus = !stackFocus;
      }
    },
    update(dt, t) {
      gearA.rotation.z += dt * 1.4 * stepSpeed;
      gearB.rotation.z -= dt * 1.8 * stepSpeed;
      aluCore.rotation.y += dt * 1.6 * stepSpeed;
      haloRing.rotation.x = Math.sin(t * 1.3) * 0.55;
      haloRing.rotation.y += dt * 1.2 * stepSpeed;

      stackBlocks.forEach((blk, idx) => {
        const wave = Math.sin(t * 2.2 * stepSpeed - idx * 0.7);
        const lift = stackFocus ? (idx + 1) * 0.14 : wave * 0.06;
        blk.position.y = 0.25 + idx * 0.38 + lift;
        blk.scale.x = 1 + Math.max(0, wave) * 0.08;
      });

      tokens.forEach((tk) => {
        const u = (t * 0.24 * stepSpeed + tk.phase) % 1;
        flowCurve.getPointAt(u, tk.mesh.position);
      });
    }
  };
}
