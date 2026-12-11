// Opens every gameplay page of the running app in headless Chrome or Edge under the production headers and
// reports console errors, CSP violations and requests to any other origin. Adapted from the roll prototype's
// tools/check-in-browser.mjs. Screenshots go to %TEMP%\marrowbyteale-page-check.
//
//   mvn spring-boot:run                                 (local profile, demo accounts seeded)
//   node tools/page-check.mjs [http://127.0.0.1:8080/]
//
// It registers a fresh player and plays the first lesson through the API (with the demo admin's answer keys, as
// the Bruno collection does), so the alchemy page can fuse that player's +0 keyboard once with the F key without
// touching the demo accounts' items. The demo password is read from MARROWBYTEALE_DEMO_PASSWORD or the .env at the
// repository root; it is only sent to the app. The DevTools port listens on 127.0.0.1 and closes on exit.
// Needs Node 22+ (global fetch and WebSocket). Exit code 0 when no page shows a problem.

import { spawn } from 'node:child_process';
import { existsSync, mkdirSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const BASE = (process.argv[2] || 'http://127.0.0.1:8080/').replace(/\/?$/, '/');
const ORIGIN = new URL(BASE).origin;
const ROOT = join(dirname(fileURLToPath(import.meta.url)), '..');
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

function demoPassword() {
  if (process.env.MARROWBYTEALE_DEMO_PASSWORD) return process.env.MARROWBYTEALE_DEMO_PASSWORD;
  const env = join(ROOT, '.env');
  if (existsSync(env)) {
    const line = readFileSync(env, 'utf8').split(/\r?\n/).find((l) => l.startsWith('MARROWBYTEALE_DEMO_PASSWORD='));
    if (line) return line.slice('MARROWBYTEALE_DEMO_PASSWORD='.length).trim();
  }
  throw new Error('Set MARROWBYTEALE_DEMO_PASSWORD or add it to .env');
}

// ------------------------------------------------------------ API set-up
async function call(method, path, token, body) {
  const headers = { Accept: 'application/json' };
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  const res = await fetch(ORIGIN + path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;
  if (!res.ok) throw new Error(`${method} ${path}: ${res.status} ${text}`);
  return data;
}

function correctAnswer(admin, view) {
  const idOf = (list, text) => list.find((o) => o.text === text).optionId;
  switch (view.type) {
    case 'MULTIPLE_CHOICE': return { optionId: idOf(view.options, admin.options.find((o) => o.correct).text) };
    case 'WORKPLACE_SCENARIO': return { optionId: idOf(view.options, admin.scenarioOptions.find((o) => o.tier === 'BEST').text) };
    case 'PREDICT_OUTPUT': return { text: admin.expectedOutput };
    case 'FILL_IN_THE_BLANK': return { text: admin.acceptedAnswers[0] };
    case 'SPOT_THE_BUG': return { lineNumber: admin.buggyLine, fixOptionId: idOf(view.fixOptions, admin.fixOptions.find((o) => o.correct).text) };
    default: {
      const used = new Set();
      return { lineKeys: admin.lines.map((l) => { const s = view.lines.find((v) => !used.has(v.lineKey) && v.text === l.text); used.add(s.lineKey); return s.lineKey; }) };
    }
  }
}

const password = demoPassword();
const admin = await call('POST', '/api/sessions', null, { email: 'admin@marrowby-teale.local', password });
const name = `pc_${Date.now().toString(36)}`;
const player = await call('POST', '/api/players', null, { username: name, email: `${name}@example.test`,
  password: 'correct horse battery', characterSprite: 'SPRITE_4', ageConfirmed: true, termsAccepted: true });
const lessons = (await call('GET', '/api/me/roadmap', player.accessToken)).chapters[0].lessons;
const keys = await call('GET', `/api/admin/challenges?lessonId=${lessons[0].id}`, admin.accessToken);
// A second run stays open on the second lesson, for the run page.
let run = await call('POST', '/api/me/runs', player.accessToken, { lessonId: lessons[0].id });
while (run.current) {
  const view = run.current;
  await call('POST', `/api/me/runs/${run.id}/answers`, player.accessToken, { challengeId: view.challengeId,
    contentVersion: view.contentVersion, answer: correctAnswer(keys.find((c) => c.id === view.challengeId), view) });
  run = await call('GET', `/api/me/runs/${run.id}`, player.accessToken);
}
const openRun = await call('POST', '/api/me/runs', player.accessToken, { lessonId: lessons[1].id });
const alchemist = await call('POST', '/api/sessions', null, { email: 'alchemist@marrowby-teale.local', password });

// ------------------------------------------------------------ browser
const BROWSERS = [
  'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe',
  'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe',
  '/usr/bin/google-chrome', '/usr/bin/chromium', '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',
];
const exe = BROWSERS.find((p) => existsSync(p));
if (!exe) { console.error('No Chrome or Edge found.'); process.exit(2); }
const shotDir = join(tmpdir(), 'marrowbyteale-page-check');
mkdirSync(shotDir, { recursive: true });
const profile = mkdtempSync(join(tmpdir(), 'page-check-profile-'));
const proc = spawn(exe, ['--headless=new', '--remote-debugging-port=0', '--remote-debugging-address=127.0.0.1',
  `--user-data-dir=${profile}`, '--no-first-run', '--no-default-browser-check', '--mute-audio',
  '--autoplay-policy=no-user-gesture-required', '--disable-extensions', '--enable-unsafe-swiftshader',
  '--window-size=1440,1000', 'about:blank'], { stdio: 'ignore' });
let port = null;
for (let i = 0; i < 100 && !port; i++) {
  await sleep(100);
  const f = join(profile, 'DevToolsActivePort');
  try { if (existsSync(f)) port = Number(readFileSync(f, 'utf8').split('\n')[0]) || null; } catch (e) { port = null; }
}
if (!port) { console.error('Browser did not start.'); proc.kill(); process.exit(2); }
const target = (await (await fetch(`http://127.0.0.1:${port}/json/list`)).json()).find((t) => t.type === 'page');
const ws = new WebSocket(target.webSocketDebuggerUrl);
await new Promise((r) => ws.addEventListener('open', r, { once: true }));

let seq = 0;
const pending = new Map();
let events = null;
const resetEvents = () => { events = { console: [], exceptions: [], log: [], offOrigin: [] }; };
resetEvents();
ws.addEventListener('message', (m) => {
  const msg = JSON.parse(m.data);
  if (msg.id && pending.has(msg.id)) { pending.get(msg.id)(msg); pending.delete(msg.id); return; }
  const p = msg.params;
  if (msg.method === 'Runtime.consoleAPICalled' && (p.type === 'error' || p.type === 'assert')) {
    events.console.push(`${p.type}: ${p.args.map((a) => a.value ?? a.description ?? '').join(' ')}`);
  }
  if (msg.method === 'Runtime.exceptionThrown') events.exceptions.push(p.exceptionDetails.exception?.description || p.exceptionDetails.text);
  if (msg.method === 'Log.entryAdded' && p.entry.level === 'error') events.log.push(`${p.entry.text} ${p.entry.url || ''}`);
  if (msg.method === 'Network.requestWillBeSent') {
    const url = p.request.url;
    if (!url.startsWith(ORIGIN) && !url.startsWith('data:') && !url.startsWith('blob:') && url !== 'about:blank') events.offOrigin.push(url);
  }
});
const send = (method, params = {}) => new Promise((res) => { const id = ++seq; pending.set(id, res); ws.send(JSON.stringify({ id, method, params })); });
const evaluate = async (expr) => {
  const r = await send('Runtime.evaluate', { expression: expr, awaitPromise: true, returnByValue: true });
  if (r.result?.exceptionDetails) throw new Error(`${expr}: ${r.result.exceptionDetails.exception?.description}`);
  return r.result?.result?.value;
};
const waitFor = async (expr, ms = 30000) => {
  const t0 = Date.now();
  while (Date.now() - t0 < ms) { if (await evaluate(expr)) return true; await sleep(150); }
  return false;
};
const shot = async (file) => {
  const r = await send('Page.captureScreenshot', { format: 'png' });
  writeFileSync(join(shotDir, `${file}.png`), Buffer.from(r.result.data, 'base64'));
};
const key = async (k, code) => {
  await send('Input.dispatchKeyEvent', { type: 'keyDown', key: k, code, text: k.length === 1 ? k : undefined });
  await send('Input.dispatchKeyEvent', { type: 'keyUp', key: k, code });
};

await send('Runtime.enable'); await send('Log.enable'); await send('Network.enable'); await send('Page.enable');
await send('Emulation.setDeviceMetricsOverride', { width: 1440, height: 1000, deviceScaleFactor: 1, mobile: false });
// CSP violations are reported to the page as events; this runs before any page script.
await send('Page.addScriptToEvaluateOnNewDocument', { source: `window.__csp = [];
  document.addEventListener('securitypolicyviolation', (e) => window.__csp.push(e.violatedDirective + ' ' + e.blockedURI));` });

async function open(path, session, ready) {
  await send('Page.navigate', { url: ORIGIN + '/' });
  await waitFor('document.readyState === "complete"');
  await evaluate(session
    ? `sessionStorage.setItem('marrowbyteale.session', ${JSON.stringify(JSON.stringify({ token: session.accessToken,
      expiresAt: session.expiresAt, role: session.me.role, username: session.me.username }))}); true`
    : 'sessionStorage.clear(); true');
  resetEvents();
  await send('Page.navigate', { url: ORIGIN + path });
  const ok = await waitFor(ready, 45000);
  await sleep(400);
  return ok;
}

const results = [];
async function check(label, path, session, ready, after) {
  const ready1 = await open(path, session, ready);
  let extra = {};
  if (after) extra = await after();
  const csp = await evaluate('window.__csp || []');
  const entry = { label, path, ready: ready1, csp, console: events.console, exceptions: events.exceptions,
    log: events.log.filter((l) => !/favicon/.test(l) && !(label === 'not-found' && /404/.test(l))), offOrigin: events.offOrigin, ...extra };
  entry.ok = ready1 && csp.length === 0 && entry.console.length === 0 && entry.exceptions.length === 0
    && entry.log.length === 0 && entry.offOrigin.length === 0 && (extra.ok !== false);
  results.push(entry);
  await shot(label);
}

const text = (id) => `((document.getElementById('${id}') || {}).textContent || '')`;
await check('landing', '/', null, 'document.querySelector("h1") !== null');
await check('login', '/login', null, '!!document.getElementById("login-form")');
await check('register', '/register', null, '!!document.getElementById("register-form")');
await check('play', '/play', player, `document.querySelectorAll('#roadmap .lesson').length > 0 && ${text('me-level')} !== '–'`);
await check('run', `/play/runs/${openRun.id}`, player, '!document.getElementById("challenge").hidden');
await check('shop', '/play/shop', player, 'document.querySelectorAll("#offers .offer").length > 0');
await check('alchemy-fuse', '/play/alchemy', player,
  '!!(window.alchemyPage && window.alchemyPage.state()) && !document.getElementById("btn-fuse").disabled', async () => {
    await shot('alchemy-before');
    await key('f', 'KeyF');
    const started = await waitFor('window.alchemyPage.state().busy', 5000);
    await sleep(1500);
    await shot('alchemy-buildup');
    const ended = await waitFor(`!window.alchemyPage.state().busy && /Success|Failed/.test(${text('roll-result')})`, 30000);
    await sleep(300);
    return { ok: started && ended, rollResult: await evaluate(text('roll-result')), renderer: await evaluate('window.alchemyPage.state().renderer') };
  });
await check('alchemy-alchemist', '/play/alchemy', alchemist,
  '!!(window.alchemyPage && window.alchemyPage.state()) && !document.getElementById("btn-fuse").disabled', async () => {
    // Pick the highest item (the demo's +9 mug) to show the destruction stakes; nothing is fused.
    await evaluate(`(() => { const s = document.getElementById('item'); const opts = Array.from(s.options).filter(o => o.value);
      const best = opts.sort((a, b) => Number(b.textContent.match(/\\+(\\d+)/)[1]) - Number(a.textContent.match(/\\+(\\d+)/)[1]))[0];
      if (best) { s.value = best.value; s.dispatchEvent(new Event('change')); } return true; })()`);
    await sleep(1200);
    return { quote: await evaluate(`${text('q-levels')} + ' ' + ${text('q-chance')} + ' ' + ${text('q-failure')}`) };
  });
await check('leaderboards', '/leaderboards', alchemist, 'document.querySelectorAll("#board tr").length > 0');
await check('admin-content', '/admin/content', admin, 'document.querySelectorAll("#chapters tr").length > 0');
await check('not-found', '/no-such-page', null, 'document.querySelector("h1") !== null');

ws.close();
proc.kill();
await sleep(500);
try { rmSync(profile, { recursive: true, force: true }); } catch (e) { /* the browser may still hold a file */ }
const report = { base: BASE, browser: exe, screenshots: shotDir, results };
writeFileSync(join(shotDir, 'report.json'), JSON.stringify(report, null, 2));
for (const r of results) {
  console.log(`${r.ok ? 'OK  ' : 'FAIL'} ${r.label.padEnd(18)} ${r.path}${r.rollResult ? `  roll: ${r.rollResult}` : ''}${r.quote ? `  quote: ${r.quote}` : ''}`);
  if (!r.ok) console.log(JSON.stringify({ ready: r.ready, csp: r.csp, console: r.console, exceptions: r.exceptions, log: r.log, offOrigin: r.offOrigin }, null, 2));
}
console.log(`Screenshots and report: ${shotDir}`);
process.exit(results.every((r) => r.ok) ? 0 : 1);
