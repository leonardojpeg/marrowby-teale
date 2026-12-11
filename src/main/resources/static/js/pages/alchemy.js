// The alchemy page: the prototype's main.js (prototypes/enhancement-roll/js/main.js) ported to the real API
// (design §13.2, §13.6). Outcome first, animation second: the page asks the server for the quote, sends the attempt
// with the chance it showed, and only after the 201 does the scene play the stored outcome. The prototype's own
// panel (target and outcome pickers, presets, tuning) stays on the prototype page; every control here also exists
// in the canvas, and both call the same functions.
import { api, ApiError } from '../lib/api.js';
import { requireRole } from '../lib/auth.js';
import { failureText, percent, plus, slot } from '../lib/format.js';

const MUTE_KEY = 'marrowbyteale.muted';
const SEEN_KEY = 'marrowbyteale.seenAttempts';
const $ = (id) => document.getElementById(id);
const errorEl = $('page-error');

const store = {
  get(k) { try { return localStorage.getItem(k); } catch (e) { return null; } },
  set(k, v) { try { localStorage.setItem(k, v); } catch (e) { /* storage unavailable */ } },
};

// Reduced motion follows the system setting only (design §13.6).
const mq = window.matchMedia('(prefers-reduced-motion: reduce)');
window.RollPrefs = { reducedMotion() { return mq.matches; } };

const state = {
  items: [],
  selectedId: null,
  lucky: false,
  duck: false,
  quote: null,
  maxed: false,
  wallet: null,
  requesting: false,
};
let scene = null;
let game = null;

// ------------------------------------------------------------ messages
function message(text) {
  errorEl.textContent = text;
  errorEl.hidden = !text;
}

// ------------------------------------------------------------ item art
// The code-drawn keyboard is the fallback for every item without its own render (design §13.6).
function artFor(item) {
  if (!item) return 'item_keyboard';
  return item.slot === 'MUG' ? 'item_kenney_mug' : 'item_keyboard';
}

function selectedItem() {
  return state.items.find((i) => i.id === state.selectedId) || null;
}

// ------------------------------------------------------------ panel
function renderWallet() {
  if (!state.wallet) return;
  $('w-beans').textContent = String(state.wallet.coffeeBeans);
  $('w-lucky').textContent = String(state.wallet.luckyCommits);
  $('w-ducks').textContent = String(state.wallet.rubberDucks);
}

function renderItems(keepDestroyed) {
  const select = $('item');
  select.textContent = '';
  const placeholder = document.createElement('option');
  placeholder.value = '';
  placeholder.textContent = state.items.length ? 'Pick an item' : 'No items left: visit the shop';
  select.appendChild(placeholder);
  state.items.forEach((item) => {
    const option = document.createElement('option');
    option.value = String(item.id);
    option.textContent = `${item.name} ${plus(item.level)} (${slot(item.slot)})`;
    select.appendChild(option);
  });
  if (!selectedItem() && !keepDestroyed) state.selectedId = state.items.length ? state.items[0].id : null;
  select.value = selectedItem() ? String(state.selectedId) : '';
}

function busy() {
  return state.requesting || (scene && scene.busy);
}

function renderControls() {
  const q = state.quote;
  const rolling = busy();
  $('lucky').checked = state.lucky;
  $('duck').checked = state.duck;
  $('duck').disabled = rolling || !q || q.failureBand === 'KEPT';
  $('lucky').disabled = rolling || !q;
  $('item').disabled = rolling;
  $('btn-fuse').disabled = rolling || !q || !q.affordable;
  $('btn-quick').disabled = rolling || !q || !q.affordable || q.fullRollRequired;
  $('btn-skip').disabled = !(scene && scene.busy);
  $('q-afford').hidden = !q || q.affordable;
  if (q) {
    $('q-levels').textContent = `${plus(q.currentLevel)} → ${plus(q.targetLevel)}`;
    $('q-chance').textContent = percent(q.chanceBasisPoints);
    $('q-beans').textContent = String(q.coffeeBeans);
    $('q-failstacks').textContent = String(q.failstacks);
    $('q-failure').textContent = failureText(q.failureBand);
    $('q-failure').className = `zone-${q.failureBand}`;
    const parts = [`Base ${percent(q.breakdown.baseBasisPoints)}`];
    if (q.failstacks) parts.push(`${q.failstacks} failstacks +${percent(q.breakdown.failstackBasisPoints)}`);
    if (state.lucky) parts.push(`Lucky Commit +${percent(q.breakdown.luckyCommitBasisPoints)}`);
    $('q-breakdown').textContent = parts.join(' · ') + '. Failstacks rise on every failure and reset on a success.';
  } else {
    ['q-levels', 'q-chance', 'q-beans', 'q-failstacks', 'q-failure'].forEach((id) => { $(id).textContent = '–'; });
    $('q-failure').className = '';
    $('q-breakdown').textContent = state.maxed ? '+15 is the highest level.' : '';
  }
}

function sceneState(extra) {
  const item = selectedItem();
  const q = state.quote;
  return Object.assign({
    itemName: item ? item.name : '',
    itemArt: artFor(item),
    current: q ? q.currentLevel : item ? item.level : 0,
    failstacks: q ? q.failstacks : 0,
    lucky: state.lucky,
    duck: state.duck,
    destroyed: !item,
    maxed: state.maxed,
    quote: q,
  }, extra || {});
}

// ------------------------------------------------------------ server calls
async function loadInventory(keepDestroyed) {
  const inventory = await api('/api/me/inventory');
  state.items = inventory.items;
  state.wallet = inventory.wallet;
  renderItems(keepDestroyed);
  renderWallet();
}

async function requote() {
  state.quote = null;
  state.maxed = false;
  const item = selectedItem();
  if (!item) {
    if (scene && !scene.busy) scene.setState(sceneState({ destroyed: true }));
    renderControls();
    return;
  }
  const params = new URLSearchParams({ ownedItemId: String(item.id), useLuckyCommit: String(state.lucky),
    useRubberDuck: String(state.duck) });
  try {
    state.quote = await api(`/api/me/enhancement-quote?${params}`);
  } catch (error) {
    if (error instanceof ApiError && error.code === 'MAX_LEVEL') {
      state.maxed = true;
    } else if (error instanceof ApiError && error.code === 'DUCK_NOT_APPLICABLE') {
      state.duck = false;
      return requote();
    } else if (error instanceof ApiError && error.code === 'ALCHEMY_LOCKED') {
      showLocked();
      return undefined;
    } else if (error instanceof ApiError && error.status === 404) {
      await loadInventory(false);
      return requote();
    } else {
      message(error.message);
    }
  }
  if (scene && !scene.busy) scene.setState(sceneState());
  renderControls();
  return undefined;
}

function seen() {
  try { return JSON.parse(sessionStorage.getItem(SEEN_KEY) || '[]'); } catch (e) { return []; }
}

function markSeen(attemptId) {
  const list = seen().filter((id) => id !== attemptId).concat([attemptId]).slice(-20);
  try { sessionStorage.setItem(SEEN_KEY, JSON.stringify(list)); } catch (e) { /* storage unavailable */ }
}

// Fuse or quick roll (design §13.2 steps 2 and 3): both buttons are disabled during the request, and the scene
// plays only the outcome the server returned.
async function fuse(quick) {
  const q = state.quote;
  if (!scene || busy() || !q || !q.affordable) return;
  if (quick && q.fullRollRequired) return;
  state.requesting = true;
  message('');
  renderControls();
  let result = null;
  try {
    result = await api('/api/me/enhancements', {
      method: 'POST',
      body: { ownedItemId: q.ownedItemId, useLuckyCommit: state.lucky, useRubberDuck: state.duck,
        expectedChanceBasisPoints: q.chanceBasisPoints },
    });
  } catch (error) {
    state.requesting = false;
    if (error instanceof ApiError && error.code === 'CHANCE_CHANGED') {
      message('The chance changed (your failstacks moved in another tab). Check the new chance and fuse again.');
      await requote();
    } else if (error instanceof ApiError && error.code === 'INSUFFICIENT_MATERIALS') {
      message(`${error.message} Visit the shop for more.`);
      await loadInventory(false);
      await requote();
    } else {
      // Network error or 5xx: no animation; show the true state from the server (§13.2 step 5).
      message(`${error.message} Nothing is shown until the server confirms; here is your item as it is now.`);
      try { await loadInventory(false); await requote(); } catch (e) { /* the message above stays */ }
    }
    renderControls();
    return;
  }
  state.requesting = false;
  state.wallet = result.wallet;
  renderWallet();
  scene.play(result, quick);
  renderControls();
}

async function showStoredResult(attemptId) {
  if (!scene || busy()) return;
  $('btn-replay').hidden = true;
  try {
    const result = await api(`/api/me/enhancements/${attemptId}`);
    if (result.item.id != null && state.items.some((i) => i.id === result.item.id)) state.selectedId = result.item.id;
    renderItems(true);
    scene.play(result, false);
    renderControls();
  } catch (error) {
    message(error.message);
  }
}

// A result less than a minute old whose reveal this tab did not see can be replayed (design §13.2 step 4).
async function offerUnseenResult() {
  try {
    const page = await api('/api/me/enhancements?size=1');
    const newest = page.items[0];
    if (newest && Date.now() - Date.parse(newest.createdAt) < 60_000 && !seen().includes(newest.id)) {
      const button = $('btn-replay');
      button.hidden = false;
      button.onclick = () => showStoredResult(newest.id);
    }
  } catch (e) { /* optional */ }
}

function renderLastResult(result) {
  const list = $('last-result');
  list.textContent = '';
  const row = (term, value) => {
    const dt = document.createElement('dt');
    dt.textContent = term;
    const dd = document.createElement('dd');
    dd.textContent = value;
    list.appendChild(dt);
    list.appendChild(dd);
  };
  const outcome = { SUCCESS: 'Success', FAILED_KEPT: 'Failed, level kept', FAILED_RESET: 'Failed, reset to +0',
    SAVED_BY_DUCK: 'Saved by the Rubber Duck', DESTROYED: 'Destroyed' }[result.outcome] || result.outcome;
  row('Outcome', outcome);
  row('Item', result.item.name);
  row('Level', result.item.destroyed ? `${plus(result.item.levelBefore)} → gone` : `${plus(result.item.levelBefore)} → ${plus(result.item.levelAfter)}`);
  row('Chance', percent(result.chanceBasisPoints));
  const used = [`${result.materialsUsed.coffeeBeans} Coffee Beans`];
  if (result.materialsUsed.luckyCommit) used.push('1 Lucky Commit');
  if (result.materialsUsed.rubberDuck) used.push('1 Rubber Duck');
  row('Spent', used.join(', '));
  row('Failstacks now', String(result.failstacksAfter));
}

// ------------------------------------------------------------ mute (Req 32.1)
let muted = store.get(MUTE_KEY) === 'true';
function applyMute() {
  if (game && game.sound) game.sound.mute = muted;
  $('mute').setAttribute('aria-pressed', String(muted));
  $('mute-label').textContent = muted ? 'Sound off' : 'Sound on';
  $('mute-icon').src = muted ? '/images/ui/audioOff.png' : '/images/ui/audioOn.png';
}

function showLocked() {
  $('alchemy').hidden = true;
  $('alchemy-locked').hidden = false;
}

// ------------------------------------------------------------ boot
function startGame() {
  game = new Phaser.Game({
    type: Phaser.AUTO,
    parent: 'game',
    width: 960,
    height: 720,
    backgroundColor: '#0d1017',
    banner: false,
    scale: { mode: Phaser.Scale.FIT, autoCenter: Phaser.Scale.CENTER_HORIZONTALLY },
    scene: [window.AlchemyScene],
  });

  game.events.on('alchemy:ready', (s) => {
    scene = s;
    // Phaser.AUTO falls back to Canvas silently; tint, bitmap masks and preFX are WebGL-only.
    $('renderer-warning').hidden = s.snapshot().renderer !== 'canvas';
    applyMute();
    scene.setState(sceneState());
    requote().then(offerUnseenResult);
  });
  game.events.on('alchemy:state', () => renderControls());
  game.events.on('alchemy:toggle', (name) => {
    if (busy()) return;
    if (name === 'duck' && (!state.quote || state.quote.failureBand === 'KEPT')) return;
    state[name] = !state[name];
    scene.sound.play('click_002', { volume: 0.6 });
    requote();
  });
  game.events.on('alchemy:fuse', ({ quick }) => fuse(quick));
  game.events.on('alchemy:roll-start', () => { $('roll-result').textContent = 'Fusing\u2026'; });
  game.events.on('alchemy:roll-end', async ({ text, result }) => {
    $('roll-result').textContent = text;
    renderLastResult(result);
    markSeen(result.attemptId);
    state.lucky = false;
    state.duck = false;
    try {
      await loadInventory(result.item.destroyed);
      await requote();
    } catch (error) {
      message(error.message);
    }
  });
  game.events.on('alchemy:dark', ({ alpha, ms }) => {
    const dim = $('roll-dim');
    dim.style.transitionDuration = `${ms}ms`;
    dim.style.opacity = String(alpha * 0.9);
  });

  // Read-only hook for tools/page-check.mjs and the browser console.
  window.alchemyPage = { game, state: () => (scene ? scene.snapshot() : null), muted: () => game.sound.mute };
}

function wireControls() {
  $('mute').addEventListener('click', () => { muted = !muted; store.set(MUTE_KEY, String(muted)); applyMute(); });
  $('item').addEventListener('change', (e) => {
    state.selectedId = e.target.value ? Number(e.target.value) : null;
    state.lucky = false;
    state.duck = false;
    message('');
    requote();
  });
  $('lucky').addEventListener('change', (e) => { state.lucky = e.target.checked; requote(); });
  $('duck').addEventListener('change', (e) => { state.duck = e.target.checked; requote(); });
  $('btn-fuse').addEventListener('click', () => fuse(false));
  $('btn-quick').addEventListener('click', () => fuse(true));
  $('btn-skip').addEventListener('click', () => scene && scene.skip());
  document.addEventListener('keydown', (e) => {
    const tag = (e.target && e.target.tagName) || '';
    if (e.key === 'Escape') { if (scene) scene.skip(); return; }
    if (/INPUT|SELECT|TEXTAREA/.test(tag) || e.ctrlKey || e.metaKey || e.altKey) return;
    if (e.key === 'f' || e.key === 'F') fuse(false);
    // Quick roll exists only for +1 to +3 (D132); Q does nothing above that, like the disabled button.
    if ((e.key === 'q' || e.key === 'Q') && state.quote && !state.quote.fullRollRequired) fuse(true);
  });
}

async function boot() {
  if (!requireRole('PLAYER')) return;
  applyMute();
  try {
    const me = await api('/api/me');
    if (!me.player || !me.player.alchemyUnlocked) {
      showLocked();
      return;
    }
    $('alchemy').hidden = false;
    await loadInventory(false);
    wireControls();
    renderControls();
    startGame();
  } catch (error) {
    message(error.message);
  }
}

boot();
