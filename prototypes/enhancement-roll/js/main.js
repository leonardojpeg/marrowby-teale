// Boots Phaser and wires the HTML control panel to the alchemy scene.
(function () {
  const MUTE_KEY = 'marrowbyteale.sound.muted';
  const MOTION_KEY = 'marrowbyteale.rollPrototype.motion';
  // The keys before the rename to Marrowby & Teale (D230). An old value is read once, when
  // the new key is absent, and copied to the new key; the old key is left as it was.
  const OLD_KEYS = { [MUTE_KEY]: 'destiny.sound.muted', [MOTION_KEY]: 'destiny.rollPrototype.motion' };
  const $ = (id) => document.getElementById(id);

  const store = {
    get(k) {
      try {
        const v = localStorage.getItem(k);
        if (v !== null || !OLD_KEYS[k]) return v;
        const old = localStorage.getItem(OLD_KEYS[k]);
        if (old !== null) store.set(k, old);
        return old;
      } catch (e) { return null; }
    },
    set(k, v) { try { localStorage.setItem(k, v); } catch (e) { /* storage unavailable */ } },
  };

  // ------------------------------------------------------------ motion
  const mq = window.matchMedia('(prefers-reduced-motion: reduce)');
  let motionPref = store.get(MOTION_KEY) || 'system';
  window.RollPrefs = {
    reducedMotion() { return motionPref === 'reduced' || (motionPref === 'system' && mq.matches); },
  };
  function showMotion() {
    $('motion').value = motionPref;
    $('motion-state').textContent = `System setting: ${mq.matches ? 'reduce motion' : 'no preference'}. ` +
      `The next roll plays ${window.RollPrefs.reducedMotion() ? 'the gentler, reduced-motion version' : 'with full motion'}.`;
  }
  // The stakes readout states the build-up length, which depends on the motion setting.
  function onMotionChange() { showMotion(); refreshReadout(); }
  $('motion').addEventListener('change', (e) => { motionPref = e.target.value; store.set(MOTION_KEY, motionPref); onMotionChange(); });
  if (mq.addEventListener) mq.addEventListener('change', onMotionChange);
  showMotion();

  // ------------------------------------------------------------ game
  const game = new Phaser.Game({
    type: Phaser.AUTO,
    parent: 'game',
    width: 960,
    height: 720,
    backgroundColor: '#0d1017',
    banner: false,
    scale: { mode: Phaser.Scale.FIT, autoCenter: Phaser.Scale.CENTER_HORIZONTALLY },
    scene: [window.AlchemyScene],
  });

  let scene = null;
  const mode = () => document.querySelector('input[name=mode]:checked').value;

  function fuse(quick) {
    if (!scene) return null;
    return scene.fuse({ mode: mode(), quick: !!quick });
  }

  // ------------------------------------------------------------ mute (Req 32.1)
  let muted = store.get(MUTE_KEY) === 'true';
  function applyMute() {
    if (game.sound) game.sound.mute = muted;
    $('mute').setAttribute('aria-pressed', String(muted));
    $('mute-label').textContent = muted ? 'Sound off' : 'Sound on';
    $('mute-icon').src = muted ? 'assets/ui/audioOff.png' : 'assets/ui/audioOn.png';
  }
  $('mute').addEventListener('click', () => { muted = !muted; store.set(MUTE_KEY, String(muted)); applyMute(); });
  // Show the remembered state at once, not only when the scene has loaded.
  applyMute();

  // ------------------------------------------------------------ panel
  const target = $('target');
  for (let t = 1; t <= 15; t++) {
    const o = document.createElement('option');
    o.value = String(t);
    o.textContent = `+${t - 1} \u2192 +${t}`;
    target.appendChild(o);
  }
  // Shown while the item sits at +15, so picking "+14 -> +15" again is a real change.
  const maxOption = document.createElement('option');
  maxOption.value = 'max';
  maxOption.textContent = '+15 (max)';
  maxOption.disabled = true;
  target.appendChild(maxOption);

  const rollInputs = () => Array.from(document.querySelectorAll('#roll-controls select, #roll-controls input, #roll-controls button, #presets button'));

  function onState(st) {
    target.value = st.current >= 15 && !st.destroyed ? 'max' : String(st.target);
    $('lucky').checked = st.lucky;
    $('duck').checked = st.duck;
    $('duck').disabled = st.busy;
    $('failstacks').value = String(st.failstacks);
    $('item-art').value = st.itemArt;
    rollInputs().forEach((el) => { el.disabled = st.busy; });
    $('btn-skip').disabled = !st.busy;
    if (!st.busy) {
      $('btn-fuse').disabled = st.destroyed || st.current >= 15;
      $('btn-quick').disabled = st.destroyed || st.target > 3;
      $('btn-restore').disabled = !st.destroyed;
    }
    const t = window.RollTuning.values, s = window.RollTuning.stakes(st.target);
    let ms = window.RollTuning.blend(t.buildupMsAtPlus1, t.buildupMsAtPlus15, s);
    if (window.RollPrefs.reducedMotion()) ms *= t.reducedBuildupScale;
    $('stakes').textContent = `At +${st.target}: stakes ${s.toFixed(2)} of 1, build-up ${(ms / 1000).toFixed(1)} s, ` +
      `reveal size ${window.RollTuning.blend(1, t.revealScaleMax, s).toFixed(2)}x. Shown chance ${st.chance.toFixed(1)}%.`;
  }

  target.addEventListener('change', () => scene && scene.setCurrent(Number(target.value) - 1));
  $('lucky').addEventListener('change', (e) => scene && scene.setMaterial('lucky', e.target.checked));
  $('duck').addEventListener('change', (e) => scene && scene.setMaterial('duck', e.target.checked));
  $('failstacks').addEventListener('change', (e) => scene && scene.setFailstacks(Number(e.target.value)));
  $('item-art').addEventListener('change', (e) => scene && scene.setItemArt(e.target.value));
  $('btn-fuse').addEventListener('click', () => fuse(false));
  $('btn-quick').addEventListener('click', () => fuse(true));
  $('btn-restore').addEventListener('click', () => scene && scene.restoreItem());
  $('btn-skip').addEventListener('click', () => scene && scene.skip());

  document.addEventListener('keydown', (e) => {
    const tag = (e.target && e.target.tagName) || '';
    if (e.key === 'Escape') { if (scene) scene.skip(); return; }
    if (/INPUT|SELECT|TEXTAREA/.test(tag) || e.ctrlKey || e.metaKey || e.altKey) return;
    if (e.key === 'f' || e.key === 'F') fuse(false);
    // Quick roll exists only for +1 to +3 (D132); Q does nothing above that, like the disabled button.
    if ((e.key === 'q' || e.key === 'Q') && scene && scene.snapshot().target <= 3) fuse(true);
  });

  // ------------------------------------------------------------ presets
  // [label, target, outcome mode, duck, quick]
  const PRESETS = [
    ['Success at +5', 5, 'success', false, false],
    ['Success at +7 (tier 1)', 7, 'success', false, false],
    ['Success at +10 (tier 2, jingle)', 10, 'success', false, false],
    ['Success at +13 (tier 3)', 13, 'success', false, false],
    ['Success at +15 (tier 4)', 15, 'success', false, false],
    ['Fail at +2 (keep level)', 2, 'fail', false, false],
    ['Fail at +6 (reset to +0)', 6, 'fail', false, false],
    ['Fail at +9 (reset to +0)', 9, 'fail', false, false],
    ['Destroy at +11', 11, 'fail', false, false],
    ['Destroy at +15', 15, 'fail', false, false],
    ['Duck save at +6', 6, 'fail', true, false],
    ['Duck save at +12', 12, 'fail', true, false],
    ['Quick roll success at +2', 2, 'success', false, true],
    ['Quick roll fail at +3', 3, 'fail', false, true],
  ];
  const presetBox = document.querySelector('#presets .buttons');
  PRESETS.forEach(([label, t, m, duck, quick]) => {
    const b = document.createElement('button');
    b.type = 'button';
    b.textContent = label;
    b.addEventListener('click', () => {
      if (!scene || scene.busy) return;
      scene.setCurrent(t - 1);
      scene.setMaterial('lucky', false);
      scene.setMaterial('duck', duck);
      document.querySelector(`input[name=mode][value=${m}]`).checked = true;
      fuse(quick);
    });
    presetBox.appendChild(b);
  });

  // ------------------------------------------------------------ tuning panel
  function fmt(v, item) {
    const dec = String(item.step).includes('.') ? String(item.step).split('.')[1].length : 0;
    return Number(v).toFixed(dec) + (item.unit ? ' ' + item.unit : '');
  }

  function buildTuning() {
    const root = $('tuning');
    root.textContent = '';
    window.ROLL_TUNING_SCHEMA.forEach((grp, gi) => {
      const det = document.createElement('details');
      if (gi === 0) det.open = true;
      const sum = document.createElement('summary');
      sum.textContent = grp.group;
      det.appendChild(sum);
      grp.items.forEach((item) => {
        const id = `tune-${item.key}`;
        const row = document.createElement('div');
        row.className = 'tune' + (item.type === 'color' ? ' color' : '');
        const lab = document.createElement('label');
        lab.htmlFor = id;
        lab.textContent = item.label;
        row.appendChild(lab);
        const val = window.RollTuning.values[item.key];
        let input;
        if (item.type === 'range') {
          input = document.createElement('input');
          input.type = 'range';
          input.min = item.min; input.max = item.max; input.step = item.step; input.value = val;
          const out = document.createElement('output');
          out.htmlFor = id;
          out.textContent = fmt(val, item);
          input.addEventListener('input', () => { window.RollTuning.set(item.key, Number(input.value)); out.textContent = fmt(input.value, item); refreshReadout(); });
          row.appendChild(input);
          row.appendChild(out);
        } else if (item.type === 'color') {
          input = document.createElement('input');
          input.type = 'color';
          input.value = val;
          input.addEventListener('input', () => window.RollTuning.set(item.key, input.value));
          row.appendChild(input);
        } else {
          input = document.createElement('select');
          item.options.forEach((opt) => {
            const [v, text] = Array.isArray(opt) ? opt : [opt, opt];
            const o = document.createElement('option');
            o.value = v; o.textContent = text;
            input.appendChild(o);
          });
          input.value = val;
          input.addEventListener('change', () => {
            window.RollTuning.set(item.key, input.value);
            if (scene && item.key.startsWith('sfx') && input.value !== 'none') scene.sound.play(input.value, { volume: 0.8 });
          });
          row.appendChild(input);
        }
        input.id = id;
        det.appendChild(row);
      });
      root.appendChild(det);
    });
  }

  function refreshReadout() { if (scene) onState(scene.snapshot()); }

  $('btn-copy').addEventListener('click', () => {
    const json = JSON.stringify(window.RollTuning.values, null, 2);
    const ta = $('tuning-json');
    ta.hidden = false;
    ta.value = json;
    ta.select();
    if (navigator.clipboard && window.isSecureContext) navigator.clipboard.writeText(json).catch(() => { /* textarea shows it */ });
  });
  $('btn-reset').addEventListener('click', () => { window.RollTuning.reset(); buildTuning(); refreshReadout(); });
  buildTuning();

  // ------------------------------------------------------------ scene events
  game.events.on('alchemy:ready', (s) => {
    scene = s;
    // Phaser.AUTO falls back to Canvas silently; tint, bitmap masks and preFX are WebGL-only.
    $('renderer-warning').hidden = s.snapshot().renderer !== 'canvas';
    applyMute();
    onState(s.snapshot());
  });
  game.events.on('alchemy:state', onState);
  game.events.on('alchemy:toggle', (name) => {
    if (!scene || scene.busy) return;
    scene.setMaterial(name, !scene.model[name]);
    scene.sound.play('click_002', { volume: 0.6 });
  });
  game.events.on('alchemy:fuse', ({ quick }) => fuse(quick));
  game.events.on('alchemy:roll-start', () => { $('result').textContent = 'Fusing\u2026'; });
  game.events.on('alchemy:roll-end', ({ text }) => { $('result').textContent = text; });
  game.events.on('alchemy:dark', ({ alpha, ms }) => {
    const el = $('page-dark');
    el.style.transitionDuration = `${ms}ms`;
    el.style.opacity = String(alpha * 0.9);
  });

  // Read-only hook for tools/check-in-browser.mjs and the browser console.
  window.rollPrototype = {
    game,
    state: () => (scene ? scene.snapshot() : null),
    muted: () => game.sound.mute,
  };
})();
