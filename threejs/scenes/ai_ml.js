import * as THREE from '../vendor/three.module.min.js';
import {
  createContactShadow,
  createStudioStage,
  makeFloatingTag
} from '../scene_utils.js';

export function createScene() {
  const group = new THREE.Group();
  group.add(createStudioStage('#818cf8'));
  group.add(createContactShadow(3.8, 0.45));

  // 4-Layer Neural Network Architecture (4 -> 6 -> 5 -> 3)
  const layers = [
    { x: -2.7, count: 4, color: 0x38bdf8, name: 'Input Layer' },
    { x: -0.9, count: 6, color: 0x818cf8, name: 'Hidden Layer 1' },
    { x: 0.9, count: 5, color: 0xa855f7, name: 'Hidden Layer 2' },
    { x: 2.7, count: 3, color: 0x10b981, name: 'Output Layer' }
  ];

  const neuronPositions = [];
  const neuronMeshes = [];
  const coreGeo = new THREE.SphereGeometry(0.14, 18, 18);
  const shellGeo = new THREE.SphereGeometry(0.21, 16, 16);
  const ringGeo = new THREE.TorusGeometry(0.24, 0.015, 8, 24);

  layers.forEach((layer, lIdx) => {
    const layerNodes = [];
    const shellMat = new THREE.MeshStandardMaterial({
      color: layer.color,
      transparent: true,
      opacity: 0.22,
      roughness: 0.15,
      metalness: 0.4
    });

    for (let i = 0; i < layer.count; i++) {
      const y = 1.65 + (i - (layer.count - 1) / 2) * 0.48;
      const z = Math.sin(i * 1.1 + lIdx) * 0.35;
      const pos = new THREE.Vector3(layer.x, y, z);
      layerNodes.push(pos);

      const nodeGroup = new THREE.Group();
      nodeGroup.position.copy(pos);
      const coreMat = new THREE.MeshStandardMaterial({
        color: layer.color,
        emissive: layer.color,
        emissiveIntensity: 0.55,
        roughness: 0.2,
        metalness: 0.7
      });
      const core = new THREE.Mesh(coreGeo, coreMat);
      const shell = new THREE.Mesh(shellGeo, shellMat);
      const ring = new THREE.Mesh(ringGeo, coreMat);
      ring.rotation.x = Math.PI / 2;
      nodeGroup.add(core, shell, ring);
      group.add(nodeGroup);
      neuronMeshes.push({ group: nodeGroup, coreMat, layerIdx: lIdx, nodeIdx: i });
    }
    neuronPositions.push(layerNodes);
  });

  // Synaptic Connections using LineSegments for crisp 60fps performance
  const lineVerts = [];
  const pulses = [];
  const pulseGeo = new THREE.SphereGeometry(0.048, 10, 10);
  const pulseMat = new THREE.MeshStandardMaterial({
    color: 0xfef08a,
    emissive: 0xfacc15,
    emissiveIntensity: 1.5
  });

  for (let l = 0; l < neuronPositions.length - 1; l++) {
    const src = neuronPositions[l];
    const dst = neuronPositions[l + 1];
    for (let i = 0; i < src.length; i++) {
      for (let j = 0; j < dst.length; j++) {
        lineVerts.push(src[i].x, src[i].y, src[i].z);
        lineVerts.push(dst[j].x, dst[j].y, dst[j].z);
        if ((i + j) % 3 === 0) {
          const pMesh = new THREE.Mesh(pulseGeo, pulseMat);
          group.add(pMesh);
          pulses.push({
            mesh: pMesh,
            from: src[i],
            to: dst[j],
            layerIdx: l,
            offset: ((i * 3 + j) % 7) / 7
          });
        }
      }
    }
  }
  const synGeo = new THREE.BufferGeometry();
  synGeo.setAttribute('position', new THREE.Float32BufferAttribute(lineVerts, 3));
  const synLines = new THREE.LineSegments(
    synGeo,
    new THREE.LineBasicMaterial({ color: 0x6366f1, transparent: true, opacity: 0.36 })
  );
  group.add(synLines);

  // 3D Gradient Descent Loss Landscape Bowl at ground level
  const terrainGeo = new THREE.PlaneGeometry(5.8, 2.8, 26, 16);
  terrainGeo.rotateX(-Math.PI / 2);
  const posAttr = terrainGeo.attributes.position;
  for (let i = 0; i < posAttr.count; i++) {
    const x = posAttr.getX(i);
    const z = posAttr.getZ(i);
    const y = 0.08 * (x * x * 0.28 + z * z * 0.65) + 0.06 * Math.sin(x * 1.4) * Math.cos(z * 1.6);
    posAttr.setY(i, Math.max(0.02, y));
  }
  terrainGeo.computeVertexNormals();
  const terrain = new THREE.Mesh(
    terrainGeo,
    new THREE.MeshStandardMaterial({
      color: 0x1e1b4b,
      emissive: 0x312e81,
      emissiveIntensity: 0.25,
      wireframe: true
    })
  );
  terrain.position.set(0, 0.04, 0);
  group.add(terrain);

  const optimizerBall = new THREE.Mesh(
    new THREE.SphereGeometry(0.11, 16, 16),
    new THREE.MeshStandardMaterial({ color: 0xf43f5e, emissive: 0xe11d48, emissiveIntensity: 1.1 })
  );
  group.add(optimizerBall);

  // Labels
  const tIn = makeFloatingTag('Input (x1..x4)', '#0f172a', '#38bdf8');
  tIn.position.set(-2.7, 2.85, 0);
  const tHid = makeFloatingTag('Hidden Layers', '#0f172a', '#a855f7');
  tHid.position.set(0, 3.2, 0);
  const tOut = makeFloatingTag('Prediction', '#0f172a', '#10b981');
  tOut.position.set(2.7, 2.65, 0);
  group.add(tIn, tHid, tOut);

  let backpropMode = false;
  const scratchVec = new THREE.Vector3();

  return {
    title: '3D AI & Machine Learning',
    fogColor: 0x0b0f22,
    defaultCamera: { position: [0.3, 3.1, 6.6], target: [0, 1.55, 0] },
    presets: [
      { position: [0.3, 3.1, 6.6], target: [0, 1.55, 0] },
      { position: [-1.4, 2.3, 3.6], target: [0, 1.65, 0] },
      { position: [2.5, 2.1, 3.3], target: [0, 0.45, 0] }
    ],
    group,
    onAction(actionId) {
      if (actionId === 'toggle_backprop') {
        backpropMode = !backpropMode;
        pulseMat.color.setHex(backpropMode ? 0xfb7185 : 0xfef08a);
        pulseMat.emissive.setHex(backpropMode ? 0xf43f5e : 0xfacc15);
      }
    },
    update(dt, t) {
      neuronMeshes.forEach((n) => {
        const phase = backpropMode ? (3 - n.layerIdx) * 0.6 : n.layerIdx * 0.6;
        const pulse = 0.5 + 0.5 * Math.sin(t * 3.0 - phase + n.nodeIdx * 0.4);
        n.coreMat.emissiveIntensity = 0.35 + pulse * 0.85;
        n.group.rotation.y += dt * 0.6;
      });

      pulses.forEach((p) => {
        const raw = (t * 0.55 + p.offset) % 1;
        const u = backpropMode ? 1 - raw : raw;
        scratchVec.lerpVectors(p.from, p.to, u);
        p.mesh.position.copy(scratchVec);
      });

      const cycle = (t * 0.35) % 1;
      const decay = 1 - cycle;
      const bx = Math.cos(t * 3.2) * 2.1 * decay;
      const bz = Math.sin(t * 3.2) * 0.9 * decay;
      const by = 0.08 * (bx * bx * 0.28 + bz * bz * 0.65) + 0.14;
      optimizerBall.position.set(bx, by, bz);
    }
  };
}
