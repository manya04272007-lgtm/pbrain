import * as THREE from '../vendor/three.module.min.js';
import {
  createContactShadow,
  createScreenCodeTexture,
  createStudioStage,
  makeFloatingTag
} from '../scene_utils.js';

export function createScene() {
  const group = new THREE.Group();
  group.add(createStudioStage('#06b6d4'));
  group.add(createContactShadow(4.1, 0.45));

  const chassisMat = new THREE.MeshStandardMaterial({ color: 0x1e293b, roughness: 0.32, metalness: 0.82 });
  const cyanMat = new THREE.MeshStandardMaterial({
    color: 0x06b6d4,
    emissive: 0x0891b2,
    emissiveIntensity: 0.75,
    roughness: 0.25,
    metalness: 0.6
  });

  // 1. Core Enterprise Router Hub (Center, composite 7 parts)
  const routerGroup = new THREE.Group();
  routerGroup.position.set(0, 0, 0);
  const routerPedestal = new THREE.Mesh(new THREE.CylinderGeometry(0.75, 0.9, 0.3, 8), chassisMat);
  routerPedestal.position.y = 0.15;
  const routerBody = new THREE.Mesh(new THREE.CylinderGeometry(0.68, 0.74, 0.48, 8), chassisMat);
  routerBody.position.y = 0.54;
  routerBody.castShadow = true;
  const routerRing = new THREE.Mesh(new THREE.TorusGeometry(0.71, 0.035, 10, 32), cyanMat);
  routerRing.rotation.x = Math.PI / 2;
  routerRing.position.y = 0.76;
  routerGroup.add(routerPedestal, routerBody, routerRing);

  for (let a = 0; a < 4; a++) {
    const ang = (a / 4) * Math.PI * 2 + Math.PI / 4;
    const ant = new THREE.Mesh(new THREE.CylinderGeometry(0.025, 0.04, 0.75, 10), chassisMat);
    ant.position.set(Math.cos(ang) * 0.48, 1.05, Math.sin(ang) * 0.48);
    ant.rotation.z = -Math.cos(ang) * 0.15;
    ant.rotation.x = Math.sin(ang) * 0.15;
    routerGroup.add(ant);
  }
  group.add(routerGroup);

  // 2. Client Laptop Node (Front-Left)
  const clientPos = new THREE.Vector3(-2.6, 0, 1.45);
  const clientGroup = new THREE.Group();
  clientGroup.position.copy(clientPos);
  const clientPlinth = new THREE.Mesh(new THREE.CylinderGeometry(0.65, 0.75, 0.28, 20), chassisMat);
  clientPlinth.position.y = 0.14;
  const laptopBase = new THREE.Mesh(new THREE.BoxGeometry(0.95, 0.06, 0.65), chassisMat);
  laptopBase.position.y = 0.31;
  const laptopLid = new THREE.Mesh(new THREE.BoxGeometry(0.95, 0.62, 0.05), chassisMat);
  laptopLid.position.set(0, 0.61, -0.3);
  laptopLid.rotation.x = -0.18;
  const laptopTex = createScreenCodeTexture(
    ['GET /api/data HTTP/2', 'TCP SYN -> SYN-ACK', 'TLS 1.3 Verified', '200 OK (18 ms)'],
    '#22d3ee',
    'CLIENT NODE'
  );
  const laptopScreen = new THREE.Mesh(
    new THREE.PlaneGeometry(0.86, 0.52),
    new THREE.MeshStandardMaterial({ map: laptopTex, emissiveMap: laptopTex, emissive: 0xffffff, emissiveIntensity: 0.45 })
  );
  laptopScreen.position.set(0, 0.61, -0.27);
  laptopScreen.rotation.x = -0.18;
  clientGroup.add(clientPlinth, laptopBase, laptopLid, laptopScreen);
  group.add(clientGroup);

  // 3. DNS & Load Balancer Tower (Back)
  const dnsPos = new THREE.Vector3(0, 0, -2.55);
  const dnsGroup = new THREE.Group();
  dnsGroup.position.copy(dnsPos);
  const dnsBody = new THREE.Mesh(new THREE.BoxGeometry(0.92, 1.85, 0.92), chassisMat);
  dnsBody.position.y = 0.925;
  dnsBody.castShadow = true;
  const dnsCore = new THREE.Mesh(
    new THREE.SphereGeometry(0.32, 18, 18),
    new THREE.MeshStandardMaterial({ color: 0xa855f7, emissive: 0x9333ea, emissiveIntensity: 0.85 })
  );
  dnsCore.position.y = 2.25;
  dnsGroup.add(dnsBody, dnsCore);
  group.add(dnsGroup);

  // 4. Cloud Server Cluster (Front-Right)
  const cloudPos = new THREE.Vector3(2.6, 0, 1.45);
  const cloudGroup = new THREE.Group();
  cloudGroup.position.copy(cloudPos);
  [-0.36, 0.36].forEach((xOff, idx) => {
    const rack = new THREE.Mesh(new THREE.BoxGeometry(0.62, 1.55 + idx * 0.25, 0.72), chassisMat);
    rack.position.set(xOff, (1.55 + idx * 0.25) / 2, 0);
    rack.castShadow = true;
    cloudGroup.add(rack);
  });
  const cloudHalo = new THREE.Mesh(
    new THREE.TorusGeometry(0.68, 0.035, 10, 32),
    new THREE.MeshStandardMaterial({ color: 0x10b981, emissive: 0x059669, emissiveIntensity: 0.8 })
  );
  cloudHalo.rotation.x = Math.PI / 2;
  cloudHalo.position.y = 2.05;
  cloudGroup.add(cloudHalo);
  group.add(cloudGroup);

  // Arched Fiber-Optic Links
  const links = [
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(-2.4, 0.55, 1.35),
      new THREE.Vector3(-1.3, 1.15, 0.75),
      new THREE.Vector3(-0.3, 0.65, 0.15)
    ]),
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(0, 0.75, -0.35),
      new THREE.Vector3(0, 1.4, -1.4),
      new THREE.Vector3(0, 1.35, -2.35)
    ]),
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(0.3, 0.65, 0.15),
      new THREE.Vector3(1.4, 1.25, 0.75),
      new THREE.Vector3(2.4, 0.9, 1.35)
    ])
  ];

  const fiberMat = new THREE.MeshStandardMaterial({
    color: 0x38bdf8,
    emissive: 0x0284c7,
    emissiveIntensity: 0.5,
    transparent: true,
    opacity: 0.72
  });
  links.forEach((curve) => {
    const tube = new THREE.Mesh(new THREE.TubeGeometry(curve, 26, 0.025, 8, false), fiberMat);
    group.add(tube);
  });

  // Animated Packets on each link
  const packets = [];
  const pktGeo = new THREE.BoxGeometry(0.14, 0.14, 0.14);
  const pktColors = [0x38bdf8, 0xc084fc, 0x34d399];
  for (let i = 0; i < 9; i++) {
    const linkIdx = i % 3;
    const mat = new THREE.MeshStandardMaterial({
      color: pktColors[linkIdx],
      emissive: pktColors[linkIdx],
      emissiveIntensity: 1.1
    });
    const mesh = new THREE.Mesh(pktGeo, mat);
    group.add(mesh);
    packets.push({ mesh, linkIdx, offset: (i / 9), reverse: i % 2 === 1 });
  }

  // Labels
  const tagRouter = makeFloatingTag('Core Router', '#0f172a', '#22d3ee');
  tagRouter.position.set(0, 1.85, 0);
  const tagClient = makeFloatingTag('Client Device', '#0f172a', '#38bdf8');
  tagClient.position.set(-2.6, 1.45, 1.45);
  const tagDns = makeFloatingTag('DNS Resolver', '#0f172a', '#c084fc');
  tagDns.position.set(0, 2.95, -2.55);
  const tagCloud = makeFloatingTag('Cloud Server', '#0f172a', '#10b981');
  tagCloud.position.set(2.6, 2.55, 1.45);
  group.add(tagRouter, tagClient, tagDns, tagCloud);

  let handshakeBoost = 1.0;

  return {
    title: '3D Networking',
    fogColor: 0x091321,
    defaultCamera: { position: [0.2, 4.1, 6.2], target: [0, 0.95, 0] },
    presets: [
      { position: [0.2, 4.1, 6.2], target: [0, 0.95, 0] },
      { position: [1.6, 2.1, 2.4], target: [0, 0.7, 0] },
      { position: [-1.2, 2.4, 3.6], target: [1.8, 1.0, 1.0] }
    ],
    group,
    onAction(actionId) {
      if (actionId === 'toggle_handshake') {
        handshakeBoost = handshakeBoost > 1.5 ? 1.0 : 2.5;
      }
    },
    update(dt, t) {
      dnsCore.position.y = 2.25 + Math.sin(t * 2.2) * 0.08;
      cloudHalo.rotation.z += dt * 1.4 * handshakeBoost;
      routerRing.rotation.z += dt * 0.8 * handshakeBoost;

      packets.forEach((p) => {
        const raw = (t * 0.42 * handshakeBoost + p.offset) % 1;
        const u = p.reverse ? 1 - raw : raw;
        links[p.linkIdx].getPointAt(u, p.mesh.position);
        p.mesh.rotation.y += dt * 3;
      });
    }
  };
}
