import * as THREE from '../vendor/three.module.min.js';
import {
  createContactShadow,
  createStudioStage,
  makeFloatingTag
} from '../scene_utils.js';

export function createScene() {
  const group = new THREE.Group();
  group.add(createStudioStage('#10b981'));
  group.add(createContactShadow(3.9, 0.45));

  const steelMat = new THREE.MeshStandardMaterial({ color: 0x1e293b, roughness: 0.35, metalness: 0.8 });

  // 1. Untrusted Internet / Threat Source Node (Left)
  const cloudGroup = new THREE.Group();
  cloudGroup.position.set(-2.9, 0, 0);
  const cloudPedestal = new THREE.Mesh(new THREE.CylinderGeometry(0.45, 0.55, 0.3, 18), steelMat);
  cloudPedestal.position.y = 0.15;
  const threatCore = new THREE.Mesh(
    new THREE.IcosahedronGeometry(0.45, 1),
    new THREE.MeshStandardMaterial({
      color: 0xf97316,
      emissive: 0xea580c,
      emissiveIntensity: 0.55,
      wireframe: true
    })
  );
  threatCore.position.y = 1.25;
  cloudGroup.add(cloudPedestal, threatCore);
  group.add(cloudGroup);

  // 2. Hexagonal Zero-Trust Firewall Shield (Center-Left)
  const firewallGroup = new THREE.Group();
  firewallGroup.position.set(-0.95, 0, 0);
  [-0.95, 0.95].forEach((zOff) => {
    const pillar = new THREE.Mesh(new THREE.BoxGeometry(0.22, 2.35, 0.24), steelMat);
    pillar.position.set(0, 1.175, zOff);
    pillar.castShadow = true;
    firewallGroup.add(pillar);
  });
  const topBeam = new THREE.Mesh(new THREE.BoxGeometry(0.26, 0.16, 2.2), steelMat);
  topBeam.position.set(0, 2.35, 0);
  firewallGroup.add(topBeam);

  const shieldMat = new THREE.MeshStandardMaterial({
    color: 0x0ea5e9,
    emissive: 0x0284c7,
    emissiveIntensity: 0.55,
    transparent: true,
    opacity: 0.36,
    side: THREE.DoubleSide,
    roughness: 0.15
  });
  const shieldWall = new THREE.Mesh(new THREE.PlaneGeometry(1.75, 2.15), shieldMat);
  shieldWall.rotation.y = Math.PI / 2;
  shieldWall.position.y = 1.18;
  firewallGroup.add(shieldWall);

  const scanBar = new THREE.Mesh(
    new THREE.BoxGeometry(0.08, 0.06, 1.72),
    new THREE.MeshStandardMaterial({ color: 0x38bdf8, emissive: 0x38bdf8, emissiveIntensity: 1.4 })
  );
  scanBar.position.y = 1.2;
  firewallGroup.add(scanBar);
  group.add(firewallGroup);

  // 3. AES-256 Encryption Cipher Rings (Center-Right)
  const vaultGroup = new THREE.Group();
  vaultGroup.position.set(0.85, 1.2, 0);
  const ringMatA = new THREE.MeshStandardMaterial({
    color: 0xf59e0b,
    emissive: 0xd97706,
    emissiveIntensity: 0.45,
    roughness: 0.25,
    metalness: 0.85
  });
  const ringMatB = new THREE.MeshStandardMaterial({
    color: 0x10b981,
    emissive: 0x059669,
    emissiveIntensity: 0.55,
    roughness: 0.25,
    metalness: 0.85
  });
  const cipherRing1 = new THREE.Mesh(new THREE.TorusGeometry(0.68, 0.055, 14, 36), ringMatA);
  cipherRing1.rotation.y = Math.PI / 2;
  const cipherRing2 = new THREE.Mesh(new THREE.TorusGeometry(0.5, 0.045, 12, 32), ringMatB);
  cipherRing2.rotation.y = Math.PI / 2;
  vaultGroup.add(cipherRing1, cipherRing2);
  group.add(vaultGroup);

  // 4. Protected Server Rack with InstancedMesh Status LEDs (Right)
  const serverGroup = new THREE.Group();
  serverGroup.position.set(2.65, 0, 0);
  const rackBody = new THREE.Mesh(new THREE.BoxGeometry(1.05, 2.3, 1.25), steelMat);
  rackBody.position.y = 1.15;
  rackBody.castShadow = true;
  serverGroup.add(rackBody);

  const ledGeo = new THREE.BoxGeometry(0.04, 0.06, 0.1);
  const ledMat = new THREE.MeshStandardMaterial({
    color: 0x22c55e,
    emissive: 0x16a34a,
    emissiveIntensity: 1.2
  });
  const leds = new THREE.InstancedMesh(ledGeo, ledMat, 24);
  const dummy = new THREE.Object3D();
  let idx = 0;
  for (let row = 0; row < 6; row++) {
    for (let col = 0; col < 4; col++) {
      dummy.position.set(-0.54, 0.45 + row * 0.28, -0.36 + col * 0.24);
      dummy.updateMatrix();
      leds.setMatrixAt(idx++, dummy.matrix);
    }
  }
  leds.instanceMatrix.needsUpdate = true;
  serverGroup.add(leds);
  group.add(serverGroup);

  // Animated Packets: Safe green packets pass all the way; Threat red packets bounce at firewall!
  const packets = [];
  const safeGeo = new THREE.BoxGeometry(0.16, 0.16, 0.16);
  const threatGeo = new THREE.OctahedronGeometry(0.14, 0);
  const safeMat = new THREE.MeshStandardMaterial({ color: 0x22c55e, emissive: 0x16a34a, emissiveIntensity: 1.0 });
  const threatMat = new THREE.MeshStandardMaterial({ color: 0xef4444, emissive: 0xdc2626, emissiveIntensity: 1.2 });

  for (let i = 0; i < 8; i++) {
    const isThreat = i % 2 === 1;
    const mesh = new THREE.Mesh(isThreat ? threatGeo : safeGeo, isThreat ? threatMat : safeMat);
    mesh.position.set(-2.9, 1.2, ((i % 3) - 1) * 0.35);
    group.add(mesh);
    packets.push({ mesh, isThreat, phase: i / 8, zBase: ((i % 3) - 1) * 0.32 });
  }

  // Labels
  const tagThreat = makeFloatingTag('Internet Traffic', '#0f172a', '#f97316');
  tagThreat.position.set(-2.9, 2.25, 0);
  const tagFw = makeFloatingTag('Firewall Shield', '#0f172a', '#38bdf8');
  tagFw.position.set(-0.95, 2.7, 0);
  const tagAes = makeFloatingTag('AES-256 Vault', '#0f172a', '#f59e0b');
  tagAes.position.set(0.85, 2.25, 0);
  const tagSrv = makeFloatingTag('Protected Server', '#0f172a', '#10b981');
  tagSrv.position.set(2.65, 2.65, 0);
  group.add(tagThreat, tagFw, tagAes, tagSrv);

  let attackSurge = false;

  return {
    title: '3D Cyber Security',
    fogColor: 0x08131d,
    defaultCamera: { position: [0.1, 3.3, 6.7], target: [0, 1.25, 0] },
    presets: [
      { position: [0.1, 3.3, 6.7], target: [0, 1.25, 0] },
      { position: [-2.1, 2.1, 2.8], target: [-0.95, 1.2, 0] },
      { position: [2.2, 2.0, 2.9], target: [1.5, 1.2, 0] }
    ],
    group,
    onAction(actionId) {
      if (actionId === 'toggle_attack') {
        attackSurge = !attackSurge;
      }
    },
    update(dt, t) {
      const speed = attackSurge ? 0.55 : 0.28;
      threatCore.rotation.y += dt * (attackSurge ? 2.4 : 0.8);
      threatCore.rotation.x += dt * 0.6;
      cipherRing1.rotation.z += dt * 1.4;
      cipherRing2.rotation.x += dt * 1.9;
      scanBar.position.y = 1.2 + Math.sin(t * 2.8) * 0.85;

      let blockedPulse = false;
      packets.forEach((pkt) => {
        const u = (t * speed + pkt.phase) % 1;
        if (pkt.isThreat) {
          // Moves from -2.7 toward firewall (-1.12), then gets deflected & shrinks
          if (u < 0.62) {
            const p = u / 0.62;
            pkt.mesh.position.set(THREE.MathUtils.lerp(-2.7, -1.12, p), 1.2 + Math.sin(u * 12) * 0.12, pkt.zBase);
            pkt.mesh.scale.setScalar(1.0);
          } else {
            blockedPulse = true;
            const bounce = (u - 0.62) / 0.38;
            pkt.mesh.position.set(THREE.MathUtils.lerp(-1.12, -2.1, bounce), 1.2 + bounce * 0.9, pkt.zBase);
            pkt.mesh.scale.setScalar(Math.max(0.05, 1 - bounce));
          }
          pkt.mesh.rotation.z += dt * 4;
        } else {
          // Safe packet passes through Firewall -> AES Rings -> Protected Server
          const x = THREE.MathUtils.lerp(-2.7, 2.15, u);
          pkt.mesh.position.set(x, 1.2 + Math.sin(u * Math.PI * 2) * 0.14, pkt.zBase * (1 - u * 0.5));
          pkt.mesh.scale.setScalar(1.0);
          pkt.mesh.rotation.y += dt * 2;
        }
      });

      shieldMat.emissiveIntensity = blockedPulse ? (attackSurge ? 1.1 : 0.8) : 0.45;
      shieldMat.color.setHex(attackSurge ? 0x38bdf8 : 0x0ea5e9);
    }
  };
}
