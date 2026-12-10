import * as THREE from './vendor/three.module.min.js';
import { OrbitControls } from './vendor/OrbitControls.js';
import { RoomEnvironment } from './vendor/RoomEnvironment.js';
import { disposeObjectTree } from './scene_utils.js';

const SCENE_LOADERS = {
  computer_lab: () => import('./scenes/computer_lab.js'),
  programming_viz: () => import('./scenes/programming_viz.js'),
  ai_ml: () => import('./scenes/ai_ml.js'),
  cyber_security: () => import('./scenes/cyber_security.js'),
  networking: () => import('./scenes/networking.js'),
  dsa_viz: () => import('./scenes/dsa_viz.js')
};

const host = document.getElementById('canvas-host');
const hudTitle = document.getElementById('hud-title');
const loadingOverlay = document.getElementById('loading-overlay');
const loadingLabel = document.getElementById('loading-label');
const dockContainer = document.getElementById('dock-container');
const btnRotate = document.getElementById('btn-rotate');
const btnFullscreen = document.getElementById('btn-fullscreen');

const renderer = new THREE.WebGLRenderer({
  antialias: true,
  powerPreference: 'high-performance',
  alpha: false
});
renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
renderer.setSize(window.innerWidth, window.innerHeight);
renderer.toneMapping = THREE.ACESFilmicToneMapping;
renderer.toneMappingExposure = 1.08;
renderer.shadowMap.enabled = true;
renderer.shadowMap.type = THREE.PCFSoftShadowMap;
host.appendChild(renderer.domElement);

const scene = new THREE.Scene();
scene.background = new THREE.Color(0x0b1220);
scene.fog = new THREE.FogExp2(0x0b1220, 0.032);

const pmrem = new THREE.PMREMGenerator(renderer);
const roomEnv = new RoomEnvironment();
const envTarget = pmrem.fromScene(roomEnv, 0.04);
scene.environment = envTarget.texture;
roomEnv.dispose();
pmrem.dispose();

const hemiLight = new THREE.HemisphereLight(0xcbe4ff, 0x161b26, 0.72);
scene.add(hemiLight);

const keyLight = new THREE.DirectionalLight(0xfff4e0, 2.15);
keyLight.position.set(6, 9, 6);
keyLight.castShadow = true;
keyLight.shadow.mapSize.set(1024, 1024);
keyLight.shadow.camera.near = 1;
keyLight.shadow.camera.far = 26;
keyLight.shadow.camera.left = -7;
keyLight.shadow.camera.right = 7;
keyLight.shadow.camera.top = 7;
keyLight.shadow.camera.bottom = -7;
keyLight.shadow.bias = -0.0008;
scene.add(keyLight);

const rimLight = new THREE.DirectionalLight(0x60a5fa, 0.85);
rimLight.position.set(-7, 5, -6);
scene.add(rimLight);

const camera = new THREE.PerspectiveCamera(46, window.innerWidth / window.innerHeight, 0.1, 80);
camera.position.set(5.4, 3.8, 6.2);

const controls = new OrbitControls(camera, renderer.domElement);
controls.enableDamping = true;
controls.dampingFactor = 0.075;
controls.enablePan = true;
controls.minDistance = 2.4;
controls.maxDistance = 16;
controls.maxPolarAngle = Math.PI * 0.48;
controls.autoRotate = true;
controls.autoRotateSpeed = 0.9;

let activeSceneController = null;
let activeSceneKey = null;
let isPaused = false;
let loadSequence = 0;

const desiredCamPos = new THREE.Vector3(5.4, 3.8, 6.2);
const desiredTarget = new THREE.Vector3(0, 0.8, 0);
let isTransitioningCam = false;
const scratchDir = new THREE.Vector3();

function setCameraGoal(posArr, targetArr) {
  desiredCamPos.set(posArr[0], posArr[1], posArr[2]);
  desiredTarget.set(targetArr[0], targetArr[1], targetArr[2]);
  isTransitioningCam = true;
}

controls.addEventListener('start', () => {
  isTransitioningCam = false;
});

async function loadScene(sceneKey) {
  const loader = SCENE_LOADERS[sceneKey];
  if (!loader) {
    console.warn('Unknown scene:', sceneKey);
    return;
  }
  const currentLoad = ++loadSequence;
  loadingLabel.textContent = 'Lazy loading 3D scene...';
  loadingOverlay.classList.remove('hidden');

  if (activeSceneController) {
    scene.remove(activeSceneController.group);
    disposeObjectTree(activeSceneController.group);
    activeSceneController = null;
  }

  try {
    const mod = await loader();
    if (currentLoad !== loadSequence) return;

    const controller = mod.createScene();
    scene.add(controller.group);
    activeSceneController = controller;
    activeSceneKey = sceneKey;

    if (controller.fogColor) {
      scene.background.set(controller.fogColor);
      scene.fog.color.set(controller.fogColor);
    }
    if (controller.defaultCamera) {
      camera.position.set(...controller.defaultCamera.position);
      controls.target.set(...controller.defaultCamera.target);
      desiredCamPos.set(...controller.defaultCamera.position);
      desiredTarget.set(...controller.defaultCamera.target);
      controls.update();
    }

    hudTitle.textContent = controller.title || sceneKey;
    loadingOverlay.classList.add('hidden');
    if (window.AndroidBridge && typeof window.AndroidBridge.onSceneReady === 'function') {
      window.AndroidBridge.onSceneReady(sceneKey);
    }
  } catch (err) {
    console.error('Failed to load 3D scene:', err);
    loadingLabel.textContent = 'WebGL scene load error';
  }
}

function setAutoRotate(enabled) {
  controls.autoRotate = !!enabled;
  btnRotate.classList.toggle('active', controls.autoRotate);
}

function resetCamera() {
  if (activeSceneController && activeSceneController.defaultCamera) {
    setCameraGoal(
      activeSceneController.defaultCamera.position,
      activeSceneController.defaultCamera.target
    );
  }
}

function zoomStep(scale) {
  scratchDir.subVectors(camera.position, controls.target);
  const currentLen = scratchDir.length();
  const nextLen = THREE.MathUtils.clamp(currentLen * scale, controls.minDistance, controls.maxDistance);
  scratchDir.normalize().multiplyScalar(nextLen);
  desiredCamPos.copy(controls.target).add(scratchDir);
  desiredTarget.copy(controls.target);
  isTransitioningCam = true;
}

function setCameraPreset(index) {
  const presets = activeSceneController?.presets;
  if (!presets || !presets[index]) {
    resetCamera();
    return;
  }
  setCameraGoal(presets[index].position, presets[index].target);
}

function triggerAction(actionId) {
  if (activeSceneController && typeof activeSceneController.onAction === 'function') {
    activeSceneController.onAction(actionId);
  }
}

function setPaused(paused) {
  isPaused = !!paused;
}

function updateRendererViewport() {
  const w = Math.max(1, host.clientWidth || window.innerWidth);
  const h = Math.max(1, host.clientHeight || window.innerHeight);
  camera.aspect = w / h;
  camera.updateProjectionMatrix();
  renderer.setSize(w, h);
}

function updateFullscreenButtonState() {
  const isFullscreen = !!(document.fullscreenElement || document.webkitFullscreenElement);
  if (btnFullscreen) {
    btnFullscreen.classList.toggle('active', isFullscreen);
    btnFullscreen.setAttribute('aria-pressed', String(isFullscreen));
    btnFullscreen.title = isFullscreen ? 'Exit Full Screen' : 'Full Screen';
    btnFullscreen.setAttribute('aria-label', isFullscreen ? 'Exit Full Screen' : 'Full Screen');
  }
  updateRendererViewport();
}

function triggerAndroidFullscreenFallback() {
  if (window.AndroidBridge && typeof window.AndroidBridge.onToggleFullscreenFallback === 'function') {
    window.AndroidBridge.onToggleFullscreenFallback();
  }
}

function toggleFullscreen() {
  const fsElement = document.fullscreenElement || document.webkitFullscreenElement;
  if (fsElement) {
    const exitFn = document.exitFullscreen || document.webkitExitFullscreen;
    if (typeof exitFn === 'function') {
      Promise.resolve(exitFn.call(document)).catch(triggerAndroidFullscreenFallback);
    } else {
      triggerAndroidFullscreenFallback();
    }
    return;
  }

  const reqFn = host.requestFullscreen || host.webkitRequestFullscreen;
  if (typeof reqFn === 'function') {
    try {
      Promise.resolve(reqFn.call(host)).catch(triggerAndroidFullscreenFallback);
    } catch (_) {
      triggerAndroidFullscreenFallback();
    }
  } else {
    triggerAndroidFullscreenFallback();
  }
}

document.getElementById('btn-zoom-in').addEventListener('click', () => zoomStep(0.8));
document.getElementById('btn-zoom-out').addEventListener('click', () => zoomStep(1.25));
document.getElementById('btn-rotate').addEventListener('click', () => setAutoRotate(!controls.autoRotate));
document.getElementById('btn-reset').addEventListener('click', () => resetCamera());
if (btnFullscreen) {
  btnFullscreen.addEventListener('click', toggleFullscreen);
}
document.getElementById('btn-dock-toggle').addEventListener('click', () => {
  dockContainer.classList.toggle('collapsed');
});
document.addEventListener('fullscreenchange', updateFullscreenButtonState);
document.addEventListener('webkitfullscreenchange', updateFullscreenButtonState);

const resizeObserver = new ResizeObserver(updateRendererViewport);
resizeObserver.observe(host);
resizeObserver.observe(document.body);

let prevTime = performance.now();
function animate(now) {
  requestAnimationFrame(animate);
  if (isPaused || document.hidden) {
    prevTime = now;
    return;
  }
  const dt = Math.min((now - prevTime) / 1000, 0.05);
  prevTime = now;

  if (isTransitioningCam) {
    const alpha = 1 - Math.exp(-6.5 * dt);
    camera.position.lerp(desiredCamPos, alpha);
    controls.target.lerp(desiredTarget, alpha);
    if (camera.position.distanceTo(desiredCamPos) < 0.02 && controls.target.distanceTo(desiredTarget) < 0.02) {
      isTransitioningCam = false;
    }
  }

  if (activeSceneController && typeof activeSceneController.update === 'function') {
    activeSceneController.update(dt, now * 0.001);
  }

  controls.update();
  renderer.render(scene, camera);
}
requestAnimationFrame(animate);

window.Pbrain3D = {
  loadScene,
  setAutoRotate,
  resetCamera,
  zoomIn: () => zoomStep(0.8),
  zoomOut: () => zoomStep(1.25),
  setCameraPreset,
  triggerAction,
  setPaused,
  toggleFullscreen,
  getActiveScene: () => activeSceneKey
};

const params = new URLSearchParams(window.location.search);
const initialScene = params.get('scene') || 'computer_lab';
loadScene(initialScene);
