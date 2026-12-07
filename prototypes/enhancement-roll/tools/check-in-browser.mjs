// Plays every outcome of the prototype in headless Chrome or Edge and reports
// console errors, off-origin requests, outcomes, mute persistence and sound
// decoding. Screenshots go to a temp folder for a human to look at.
//
//   python serve.py                      (in another terminal)
//   node tools/check-in-browser.mjs [http://127.0.0.1:8137/]
//
// The DevTools port is opened by the browser on 127.0.0.1 only and closed on exit.
// Needs Node 22+ (global WebSocket).
//
// Cold loads: each run uses a brand-new browser profile. On this managed machine a new
// profile first installs the policy-forced extensions, and with extensions on, the cold first
// load stalled in 1 of 5 headless and 1 of 2 headed runs. The check therefore starts the
// browser with --disable-extensions, so it does not cover that setup. A person opening the
// page in a brand-new managed Chrome profile may still see a blank canvas; reloading fixes it.

import { spawn } from 'node:child_process';
import { mkdtempSync, readFileSync, writeFileSync, existsSync, mkdirSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';

const BASE = process.argv[2] || 'http://127.0.0.1:8137/';
const ORIGIN = new URL(BASE).origin;
const BROWSERS = [
  'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe',
  'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe',
  '/usr/bin/google-chrome', '/usr/bin/chromium', '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',
];
const exe = BROWSERS.find((p) => existsSync(p));
if (!exe) { console.error('No Chrome or Edge found.'); process.exit(2); }

const shotDir = join(tmpdir(), 'enhancement-roll-shots');
mkdirSync(shotDir, { recursive: true });
const profile = mkdtempSync(join(tmpdir(), 'roll-check-profile-'));
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

const proc = spawn(exe, [
  '--headless=new', '--remote-debugging-port=0', '--remote-debugging-address=127.0.0.1', `--user-data-dir=${profile}`,
  '--no-first-run', '--no-default-browser-check', '--autoplay-policy=no-user-gesture-required', '--mute-audio',
  // A fresh profile installs any policy-forced extensions first; on a managed machine that
  // stalled the page's asset requests in about half of the cold loads, so leave them out.
  '--disable-extensions',
  '--enable-unsafe-swiftshader', '--window-size=1440,1000', 'about:blank',
], { stdio: 'ignore' });

let port = null;
for (let i = 0; i < 100 && !port; i++) {
  await sleep(100);
  const f = join(profile, 'DevToolsActivePort');
  // The browser may still hold the file open while writing it (EBUSY on Windows); retry.
  try { if (existsSync(f)) port = Number(readFileSync(f, 'utf8').split('\n')[0]) || null; } catch (e) { port = null; }
}
if (!port) { console.error('Browser did not start.'); proc.kill(); process.exit(2); }

const targets = await (await fetch(`http://127.0.0.1:${port}/json/list`)).json();
const page = targets.find((t) => t.type === 'page');
const ws = new WebSocket(page.webSocketDebuggerUrl);
await new Promise((r) => ws.addEventListener('open', r, { once: true }));

let seq = 0;
const pending = new Map();
const events = { console: [], exceptions: [], log: [], requests: [], failed: [] };
ws.addEventListener('message', (m) => {
  const msg = JSON.parse(m.data);
  if (msg.id && pending.has(msg.id)) { pending.get(msg.id)(msg); pending.delete(msg.id); return; }
  const p = msg.params;
  if (msg.method === 'Runtime.consoleAPICalled' && (p.type === 'error' || p.type === 'warning' || p.type === 'assert')) {
    events.console.push(`${p.type}: ${p.args.map((a) => a.value ?? a.description ?? '').join(' ')}`);
  }
  if (msg.method === 'Runtime.exceptionThrown') events.exceptions.push(p.exceptionDetails.exception?.description || p.exceptionDetails.text);
  if (msg.method === 'Log.entryAdded' && (p.entry.level === 'error' || p.entry.level === 'warning')) events.log.push(`${p.entry.level}: ${p.entry.text} ${p.entry.url || ''}`);
  if (msg.method === 'Network.requestWillBeSent') events.requests.push(p.request.url);
  if (msg.method === 'Network.loadingFailed' && !p.canceled) events.failed.push(`${p.errorText} ${p.requestId}`);
});
const send = (method, params = {}) => new Promise((res) => { const id = ++seq; pending.set(id, res); ws.send(JSON.stringify({ id, method, params })); });
const evaluate = async (expr) => {
  const r = await send('Runtime.evaluate', { expression: expr, awaitPromise: true, returnByValue: true });
  if (r.result?.exceptionDetails) throw new Error(`${expr}: ${r.result.exceptionDetails.exception?.description}`);
  return r.result?.result?.value;
};
const shot = async (name) => {
  const r = await send('Page.captureScreenshot', { format: 'png' });
  writeFileSync(join(shotDir, `${name}.png`), Buffer.from(r.result.data, 'base64'));
};
const waitFor = async (expr, ms = 30000) => {
  const t0 = Date.now();
  while (Date.now() - t0 < ms) { if (await evaluate(expr)) return true; await sleep(100); }
  return false;
};

await send('Runtime.enable'); await send('Log.enable'); await send('Network.enable'); await send('Page.enable');
await send('Emulation.setDeviceMetricsOverride', { width: 1440, height: 1000, deviceScaleFactor: 1, mobile: false });

const results = { browser: exe, base: BASE, checks: {}, scenarios: [] };

async function load() {
  await send('Page.navigate', { url: BASE });
  return waitFor('!!(window.rollPrototype && window.rollPrototype.state())', 45000);
}

// The first load warms up a cold browser profile; the second (with clean storage) is the one measured.
// It is part of the exit status: the author's first visit is a cold load too.
const firstT0 = Date.now();
results.checks.firstLoad = await load();
results.checks.firstLoadMs = Date.now() - firstT0;
if (!results.checks.firstLoad) {
  // Record where the stall is, so a failure has a cause to look at.
  results.checks.firstLoadStall = await evaluate(`(() => { const g = window.rollPrototype && window.rollPrototype.game;
    const s = g && g.scene.getScene('alchemy'); const l = s && s.load;
    return { readyState: document.readyState, game: !!g, scene: !!s,
      loader: l ? { state: l.state, progress: l.progress, total: l.totalToLoad, complete: l.totalComplete, failed: l.totalFailed,
        inflight: (l.inflight.entries || []).map((f) => f.src || f.key) } : null,
      audio: g && g.sound && g.sound.context ? g.sound.context.state : null }; })()`);
  console.error('WARNING: first (cold) page load did not finish within 45 s; see checks.firstLoadStall.');
}
await sleep(500);
await evaluate('localStorage.removeItem("marrowbyteale.sound.muted"); localStorage.removeItem("marrowbyteale.rollPrototype.tuning"); localStorage.removeItem("marrowbyteale.rollPrototype.motion"); true');
const loadT0 = Date.now();
results.checks.pageLoads = await load();
results.checks.pageLoadMs = Date.now() - loadT0;
await sleep(500);
results.renderer = await evaluate('window.rollPrototype.state().renderer');
const warnHidden = await evaluate('document.getElementById("renderer-warning").hidden');
results.checks.rendererWarning = { renderer: results.renderer, hidden: warnHidden, ok: warnHidden === (results.renderer === 'webgl') };
results.preFX = await evaluate('!!window.rollPrototype.game.scene.getScene("alchemy").item.preFX');
results.sounds = await evaluate(`(() => { const c = window.rollPrototype.game.cache.audio; return window.ROLL_SOUND_FILES.map(k => [k, c.exists(k) ? Number(c.get(k).duration.toFixed(2)) : null]); })()`);
await shot('00-idle');

// [preset label, expected outcome, short name]
const scenarios = [
  ['Success at +5', 'success', 'success-5'],
  ['Success at +7 (tier 1)', 'success', 'success-7'],
  ['Success at +10 (tier 2, jingle)', 'success', 'success-10'],
  ['Success at +13 (tier 3)', 'success', 'success-13'],
  ['Success at +15 (tier 4)', 'success', 'success-15'],
  ['Fail at +2 (keep level)', 'keep', 'fail-keep-2'],
  ['Fail at +6 (reset to +0)', 'reset', 'fail-reset-6'],
  ['Destroy at +11', 'destroy', 'destroy-11'],
  ['Destroy at +15', 'destroy', 'destroy-15'],
  ['Duck save at +6', 'duck', 'duck-6'],
  ['Duck save at +12', 'duck', 'duck-12'],
  ['Quick roll success at +2', 'success', 'quick-success-2'],
  ['Quick roll fail at +3', 'keep', 'quick-fail-3'],
];

async function runPreset(label, expected, name) {
  const outcomeBox = 'window.__lastOutcome';
  await evaluate(`(() => { window.__lastOutcome = null; const g = window.rollPrototype.game;
    g.events.once('alchemy:roll-end', (e) => { window.__lastOutcome = e; }); return true; })()`);
  const timing = await evaluate(`(() => { const t = window.RollTuning.values; const target = ${JSON.stringify(label)}.match(/\\+(\\d+)/)[1] * 1;
    const s = window.RollTuning.stakes(target); const rm = window.RollPrefs.reducedMotion();
    let b = window.RollTuning.blend(t.buildupMsAtPlus1, t.buildupMsAtPlus15, s); if (rm) b *= t.reducedBuildupScale;
    const reveal = t.absorbMs + b + t.hitchMs + t.chokeMs;
    return { absorb: t.absorbMs, buildup: b, hitch: t.hitchMs,
      shatter: reveal + t.crackDelayMs + Math.round(t.crackStages) * t.crackStageMs + 250, duckHit: reveal + t.duckFlyMs + 250 }; })()`);
  const clicked = await evaluate(`(() => { const b = Array.from(document.querySelectorAll('#presets button')).find(x => x.textContent === ${JSON.stringify(label)}); if (!b) return false; b.click(); return true; })()`);
  const t0 = Date.now();
  if (!label.startsWith('Quick')) {
    await sleep(timing.absorb + timing.buildup * 0.75);
    await shot(`${name}-a-buildup`);
    await sleep(Math.max(0, timing.absorb + timing.buildup + timing.hitch + 500 - (Date.now() - t0)));
    await shot(`${name}-b-reveal`);
    const extra = expected === 'destroy' ? timing.shatter : expected === 'duck' ? timing.duckHit : 0;
    if (extra) {
      await sleep(Math.max(0, extra - (Date.now() - t0)));
      await shot(`${name}-d-${expected === 'destroy' ? 'shatter' : 'duck-hit'}`);
    }
    await sleep(1300);
    await shot(`${name}-c-after`);
  } else {
    await sleep(450);
    await shot(`${name}-b-reveal`);
  }
  const done = await waitFor(`!!${outcomeBox}`, 40000);
  const ev = await evaluate(outcomeBox);
  const st = await evaluate('window.rollPrototype.state()');
  return { label, clicked, expected, got: ev && ev.outcome, ok: clicked && done && ev && ev.outcome === expected, ms: Date.now() - t0, text: ev && ev.text, after: { current: st.current, destroyed: st.destroyed, failstacks: st.failstacks, duck: st.duck } };
}

for (const [label, expected, name] of scenarios) {
  results.scenarios.push(await runPreset(label, expected, name));
  if (name === 'success-15') {
    // At +15 the dropdown shows "+15 (max)", so picking "+14 -> +15" sets up another +15 attempt.
    results.checks.retryAtMax = await evaluate(`(() => { const sel = document.getElementById('target'); const shown = sel.value;
      sel.value = '15'; sel.dispatchEvent(new Event('change')); const st = window.rollPrototype.state();
      return { shownAtMax: shown, currentAfterPick: st.current, fuseEnabled: !document.getElementById('btn-fuse').disabled,
        ok: shown === 'max' && st.current === 14 && !document.getElementById('btn-fuse').disabled }; })()`);
  }
}

// Reduced-motion versions of the heaviest reveals.
await evaluate(`(() => { const m = document.getElementById('motion'); m.value = 'reduced'; m.dispatchEvent(new Event('change')); return true; })()`);
for (const [label, expected, name] of [['Success at +13 (tier 3)', 'success', 'rm-success-13'], ['Destroy at +11', 'destroy', 'rm-destroy-11'], ['Duck save at +12', 'duck', 'rm-duck-12']]) {
  results.scenarios.push({ ...(await runPreset(label, expected, name)), reducedMotion: true });
}
await evaluate(`(() => { const m = document.getElementById('motion'); m.value = 'system'; m.dispatchEvent(new Event('change')); return true; })()`);

// Random by the shown chance at +5: outcome must be success or reset.
await evaluate(`(() => { const s = window.rollPrototype.game.scene.getScene('alchemy'); s.setCurrent(4); s.setMaterial('duck', false);
  document.querySelector('input[name=mode][value=random]').checked = true; window.__lastOutcome = null;
  window.rollPrototype.game.events.once('alchemy:roll-end', (e) => { window.__lastOutcome = e; });
  document.getElementById('btn-fuse').click(); return true; })()`);
await waitFor('!!window.__lastOutcome', 40000);
const rnd = await evaluate('window.__lastOutcome');
results.checks.randomMode = { got: rnd && rnd.outcome, ok: !!rnd && ['success', 'reset'].includes(rnd.outcome) };

// Skip mid-roll keeps the decided outcome (Req 28.9).
await evaluate(`(() => { window.__lastOutcome = null; window.rollPrototype.game.events.once('alchemy:roll-end', (e) => { window.__lastOutcome = e; });
  Array.from(document.querySelectorAll('#presets button')).find(x => x.textContent === 'Destroy at +15').click(); return true; })()`);
await sleep(1500);
await send('Input.dispatchKeyEvent', { type: 'keyDown', key: 'Escape', code: 'Escape', windowsVirtualKeyCode: 27 });
await send('Input.dispatchKeyEvent', { type: 'keyUp', key: 'Escape', code: 'Escape', windowsVirtualKeyCode: 27 });
await waitFor('!!window.__lastOutcome', 5000);
const sk = await evaluate('window.__lastOutcome');
results.checks.skipKeepsOutcome = { got: sk && sk.outcome, ok: !!sk && sk.outcome === 'destroy' };
await shot('skip-after');

// Mute persists across a reload.
await evaluate('document.getElementById("mute").click(); true');
const stored = await evaluate('localStorage.getItem("marrowbyteale.sound.muted")');
await load();
await sleep(400);
const afterReload = await evaluate('({ muted: window.rollPrototype.muted(), pressed: document.getElementById("mute").getAttribute("aria-pressed") })');
await evaluate('document.getElementById("mute").click(); true');
await load();
await sleep(400);
const afterUnmute = await evaluate('window.rollPrototype.muted()');
results.checks.mutePersists = { stored, afterReload, afterUnmuteReload: afterUnmute, ok: stored === 'true' && afterReload.muted === true && afterReload.pressed === 'true' && afterUnmute === false };

// Tuning slider applies and is remembered.
await evaluate(`(() => { const el = document.getElementById('tune-sweepMs'); el.value = 1200; el.dispatchEvent(new Event('input')); return true; })()`);
await load();
await sleep(300);
const tuned = await evaluate('window.RollTuning.values.sweepMs');
await evaluate('document.getElementById("btn-reset").click(); true');
results.checks.tuningRemembered = { sweepMsAfterReload: tuned, ok: tuned === 1200 };

const offOrigin = events.requests.filter((u) => !u.startsWith(ORIGIN) && !u.startsWith('data:') && !u.startsWith('blob:') && u !== 'about:blank');
results.checks.consoleErrors = { console: events.console, exceptions: events.exceptions, log: events.log, failed: events.failed,
  ok: !events.console.length && !events.exceptions.length && !events.log.length && !events.failed.length };
results.checks.nothingOffOrigin = { requests: events.requests.length, offOrigin, ok: offOrigin.length === 0 };
results.checks.allScenarios = results.scenarios.every((s) => s.ok);
results.screenshots = shotDir;

console.log(JSON.stringify(results, null, 2));
ws.close();
proc.kill();
await sleep(300);
try { rmSync(profile, { recursive: true, force: true }); } catch (e) { /* profile still locked */ }
const ok = results.checks.firstLoad && results.checks.pageLoads && results.checks.allScenarios && results.checks.retryAtMax?.ok && results.checks.consoleErrors.ok && results.checks.nothingOffOrigin.ok
  && results.checks.mutePersists.ok && results.checks.randomMode.ok && results.checks.skipKeepsOutcome.ok && results.checks.tuningRemembered.ok && results.checks.rendererWarning.ok;
process.exit(ok ? 0 : 1);
