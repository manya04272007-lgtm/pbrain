import * as THREE from '../vendor/three.module.min.js';
import {
  createContactShadow,
  createStudioStage,
  makeFloatingTag
} from '../scene_utils.js';

export function createScene() {
  const group = new THREE.Group();
  group.add(createStudioStage('#f59e0b'));
  group.add(createContactShadow(4.0, 0.45));

  // Left: Balanced 3D Binary Search Tree (7 nodes: 50 -> 30,70 -> 20,40,60,80)
  const bstGroup = new THREE.Group();
  bstGroup.position.set(-1.35, 0, 0);

  const nodesSpec = [
    { val: '50', x: 0, y: 2.65, z: 0, parent: -1 },
    { val: '30', x: -1.15, y: 1.75, z: 0.25, parent: 0 },
    { val: '70', x: 1.15, y: 1.75, z: -0.25, parent: 0 },
    { val: '20', x: -1.75, y: 0.85, z: 0.45, parent: 1 },
    { val: '40', x: -0.58, y: 0.85, z: 0.05, parent: 1 },
    { val: '60', x: 0.58, y: 0.85, z: -0.05, parent: 2 },
    { val: '80', x: 1.75, y: 0.85, z: -0.45, parent: 2 }
  ];

  const nodeGeo = new THREE.SphereGeometry(0.24, 20, 20);
  const collarGeo = new THREE.TorusGeometry(0.28, 0.025, 10, 28);
  const edgeMat = new THREE.MeshStandardMaterial({ color: 0x64748b, roughness: 0.35, metalness: 0.75 });

  const nodeEntries = nodesSpec.map((spec) => {
    const mat = new THREE.MeshStandardMaterial({
      color: 0x3b82f6,
      emissive: 0x1d4ed8,
      emissiveIntensity: 0.35,
      roughness: 0.25,
      metalness: 0.65
    });
    const sphere = new THREE.Mesh(nodeGeo, mat);
    sphere.position.set(spec.x, spec.y, spec.z);
    sphere.castShadow = true;

    const collar = new THREE.Mesh(collarGeo, mat);
    collar.position.copy(sphere.position);
    collar.rotation.x = Math.PI / 2;

    const tag = makeFloatingTag(spec.val, '#0f172a', '#f59e0b');
    tag.scale.set(0.68, 0.26, 1);
    tag.position.set(spec.x, spec.y + 0.38, spec.z);

    bstGroup.add(sphere, collar, tag);
    return { spec, sphere, mat };
  });

  // Edges connecting parent -> child
  nodesSpec.forEach((spec) => {
    if (spec.parent < 0) return;
    const p = nodesSpec[spec.parent];
    const start = new THREE.Vector3(p.x, p.y, p.z);
    const end = new THREE.Vector3(spec.x, spec.y, spec.z);
    const dir = new THREE.Vector3().subVectors(end, start);
    const len = dir.length();
    const edge = new THREE.Mesh(new THREE.CylinderGeometry(0.035, 0.035, len, 10), edgeMat);
    edge.position.copy(start).addScaledVector(dir, 0.5);
    edge.quaternion.setFromUnitVectors(new THREE.Vector3(0, 1, 0), dir.normalize());
    bstGroup.add(edge);
  });

  // Traversal Beacon
  const beacon = new THREE.Mesh(
    new THREE.SphereGeometry(0.11, 14, 14),
    new THREE.MeshStandardMaterial({ color: 0xfef08a, emissive: 0xfacc15, emissiveIntensity: 1.6 })
  );
  bstGroup.add(beacon);
  group.add(bstGroup);

  // Right: 3D Sorting Bars Plinth (Animated Bubble/Selection Swap Visualization)
  const sortGroup = new THREE.Group();
  sortGroup.position.set(2.1, 0, 0);
  const sortPlinth = new THREE.Mesh(
    new THREE.BoxGeometry(2.3, 0.16, 1.35),
    new THREE.MeshStandardMaterial({ color: 0x1e293b, roughness: 0.4, metalness: 0.7 })
  );
  sortPlinth.position.y = 0.08;
  sortGroup.add(sortPlinth);

  const heights = [0.65, 1.65, 0.95, 2.05, 1.25, 0.45];
  const bars = heights.map((h, i) => {
    const mat = new THREE.MeshStandardMaterial({
      color: 0xf59e0b,
      emissive: 0xd97706,
      emissiveIntensity: 0.3,
      roughness: 0.28,
      metalness: 0.55
    });
    const bar = new THREE.Mesh(new THREE.BoxGeometry(0.24, h, 0.34), mat);
    bar.position.set(-0.82 + i * 0.33, 0.16 + h / 2, 0);
    bar.castShadow = true;
    sortGroup.add(bar);
    return { bar, mat, baseHeight: h, slot: i };
  });
  group.add(sortGroup);

  // Labels
  const bstTag = makeFloatingTag('Binary Search Tree', '#0f172a', '#38bdf8');
  bstTag.position.set(-1.35, 3.35, 0);
  const sortTag = makeFloatingTag('Sorting Bars', '#0f172a', '#f59e0b');
  sortTag.position.set(2.1, 2.65, 0);
  group.add(bstTag, sortTag);

  // In-order traversal sequence indices: 20(3), 30(1), 40(4), 50(0), 60(5), 70(2), 80(6)
  const inorderSeq = [3, 1, 4, 0, 5, 2, 6];
  let fastMode = false;
  const scratchTarget = new THREE.Vector3();

  return {
    title: '3D DSA Visualization',
    fogColor: 0x0c1120,
    defaultCamera: { position: [0.3, 3.4, 6.8], target: [0.3, 1.45, 0] },
    presets: [
      { position: [0.3, 3.4, 6.8], target: [0.3, 1.45, 0] },
      { position: [-1.4, 2.5, 4.3], target: [-1.35, 1.65, 0] },
      { position: [2.2, 2.1, 3.6], target: [2.1, 1.15, 0] }
    ],
    group,
    onAction(actionId) {
      if (actionId === 'toggle_speed') {
        fastMode = !fastMode;
      }
    },
    update(dt, t) {
      const rate = fastMode ? 1.8 : 0.9;
      const stepFloat = (t * rate) % inorderSeq.length;
      const idxA = Math.floor(stepFloat);
      const idxB = (idxA + 1) % inorderSeq.length;
      const frac = stepFloat - idxA;

      const nodeA = nodeEntries[inorderSeq[idxA]].sphere.position;
      const nodeB = nodeEntries[inorderSeq[idxB]].sphere.position;
      scratchTarget.lerpVectors(nodeA, nodeB, frac);
      beacon.position.copy(scratchTarget);
      beacon.position.y += Math.sin(frac * Math.PI) * 0.28;

      nodeEntries.forEach((entry, nIdx) => {
        const isActive = nIdx === inorderSeq[idxA];
        entry.mat.color.setHex(isActive ? 0x10b981 : 0x3b82f6);
        entry.mat.emissive.setHex(isActive ? 0x059669 : 0x1d4ed8);
        entry.mat.emissiveIntensity = isActive ? 1.15 : 0.3;
      });

      // Animate sorting bars wave + swap highlight
      const activeBar = Math.floor((t * 1.5 * rate) % bars.length);
      bars.forEach((item, i) => {
        const isSwap = i === activeBar || i === (activeBar + 1) % bars.length;
        const scaleY = 1 + 0.14 * Math.sin(t * 2.4 * rate + i * 0.8);
        item.bar.scale.y = scaleY;
        item.bar.position.y = 0.16 + (item.baseHeight * scaleY) / 2;
        item.mat.color.setHex(isSwap ? 0x10b981 : 0xf59e0b);
        item.mat.emissive.setHex(isSwap ? 0x059669 : 0xd97706);
      });
    }
  };
}
