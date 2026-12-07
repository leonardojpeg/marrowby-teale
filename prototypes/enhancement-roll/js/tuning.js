// Marrowby & Teale enhancement roll prototype: every feel knob in one place.
//
// ROLL_TUNING_DEFAULTS holds the shipped values. The "Tuning" panel on the
// page shows a control for each entry in ROLL_TUNING_SCHEMA, applies changes
// live and remembers them in localStorage. "Copy tuning as JSON" copies the
// current values, so they can be pasted back here as the new defaults.
//
// Stakes scaling (Req 28.8): s = ((target - 1) / 14) ^ stakesCurve, so s is 0
// at +1 and 1 at +15. Values named "...AtPlus1" / "...AtPlus15" are blended by
// s; values marked "at +15" are scaled down for lower targets.

window.ROLL_TUNING_DEFAULTS = {
  // Stakes
  stakesCurve: 1.3,
  revealScaleMax: 2.0,        // reveals at +15 are this many times bigger than at +1

  // Fuse and build-up (Req 28.3)
  absorbMs: 500,              // materials fly from their slots into the item
  buildupMsAtPlus1: 2500,
  buildupMsAtPlus15: 8000,
  buildupGlowColor: '#8fd3ff',
  buildupGlowMax: 6,          // glow strength on the item at the end of the build-up
  buildupPulseStartHz: 1.2,   // glow pulse rate at the start of the build-up
  buildupPulseEndHz: 7,       // ... and at the end
  buildupMotes: 1.0,          // sparks drawn in toward the item (0 = none)
  buildupShakePx: 3,          // item tremble at the end of the build-up, at +15
  buildupPitchStart: 0.8,     // build-up sound playback rate at the start
  buildupPitchEnd: 1.6,       // ... and at the end (the "rising" sound)
  hitchMs: 300,               // held breath: glow contracts, sound cuts, before the reveal

  // Success (Req 28.4)
  sweepMs: 700,               // the glow sweeping left to right
  sweepColor: '#ffffff',
  sweepAngle: -18,            // degrees; 0 = vertical band
  convergeMs: 600,            // bright sparks converging onto the item
  sealColor: '#ffd75e',
  sealFlash: 0.85,            // brightness of the seal flash at +15 (0..1)
  sealSparkles: 1.0,          // burst size multiplier
  sealShake: 0.004,           // camera shake on the seal at +15 (0 = none)

  // Failure (Req 28.5)
  chokeMs: 450,               // the glow sputters out
  dustColor: '#7b3fb0',
  dustAmount: 1.0,
  dustMs: 1600,
  degradeGrey: 0.55,          // how grey the item turns while degrading (0..1)
  resetTickMs: 90,            // speed of the level counting down to +0
  darkAlphaAtPlus1: 0.45,
  darkAlphaAtPlus15: 0.85,
  darkInMs: 500,
  darkHoldMs: 1400,
  darkOutMs: 900,
  darkScope: 'page',          // 'page' darkens the page around the box too; 'box' only the game area

  // Destruction (Req 28.6)
  crackStages: 3,
  crackStageMs: 500,
  shardCount: 14,
  shatterMs: 1400,
  shatterShake: 0.012,        // camera shake on the shatter at +15

  // Rubber Duck save (Req 28.7)
  duckFlyMs: 450,
  duckHoldMs: 800,
  duckDarkFactor: 0.5,        // darkness during a save, relative to a normal failure

  // Quick roll for +1 to +3 (D132)
  quickRollMs: 700,
  quickResultHoldMs: 1000,    // quick-roll result stays on screen

  // After the reveal
  resultHoldMs: 1600,
  bannerInMs: 320,            // SUCCESS / FAILED / ... banner entrance, full motion
  bannerInReducedMs: 500,     // ... and its plain fade-in with reduced motion
  successSettleMs: 400,       // pause after the success banner before the result hold
  failureSettleMs: 600,       // pause after a failure (keep or reset) before the result hold
  resetPauseMs: 350,          // pause between the FAILED banner and the reset count-down
  crackDelayMs: 450,          // pause between the dust and the first crack on a destruction
  duckSettleMs: 500,          // pause after the SAVED banner before the result hold

  // Reduced motion (prefers-reduced-motion)
  reducedBuildupScale: 1.0,   // build-up length vs full motion; keeps the stakes scaling (Req 28.8)

  // Glow tiers (Req 10.9, D116)
  tier1Color: '#5ec8ff',      // +7
  tier2Color: '#b46bff',      // +10
  tier3Color: '#ffb43c',      // +13
  tier4Color: '#fff3c4',      // +15 (also cycles through the other tier colours)
  tierGlowStrength: 1.0,

  // Sound (Req 32.1, D109, D208)
  masterVolume: 0.8,
  sfxBuildup: 'forceField_000',
  sfxSweep: 'phaserUp3',
  sfxSeal: 'impactBell_heavy_000',
  sfxChime: 'powerUp7',
  sfxJingle: 'jingles_STEEL07', // success at +10 to +15 only (D208)
  sfxFailure: 'lowFrequency_explosion_000',
  sfxDust: 'impactSoft_heavy_001',
  sfxResetTick: 'tick_002',
  sfxCrack: 'impactGlass_light_000',
  sfxShatter: 'impactGlass_heavy_000',
  sfxDuck: 'impactPunch_medium_000',
  sfxDuckPop: 'pluck_002',
  sfxQuickSuccess: 'confirmation_001',
  sfxQuickFail: 'error_004',
};

// Every sound file in assets/sfx, keyed by file name without extension.
window.ROLL_SOUND_FILES = [
  'forceField_000', 'forceField_002', 'spaceEngineLow_002', 'engineCircular_000',
  'phaserUp3', 'zapThreeToneUp', 'maximize_008',
  'impactBell_heavy_000', 'impactBell_heavy_002', 'impactMetal_heavy_001',
  'powerUp2', 'powerUp7', 'powerUp11', 'threeTone2', 'confirmation_004',
  'jingles_STEEL07', 'jingles_SAX07', 'jingles_PIZZI07', 'jingles_STEEL01',
  'lowFrequency_explosion_000', 'lowFrequency_explosion_001', 'lowDown', 'phaserDown3',
  'impactSoft_heavy_001', 'explosionCrunch_000',
  'tick_002', 'click_003',
  'impactGlass_light_000', 'impactGlass_light_002', 'glass_001',
  'impactGlass_heavy_000', 'impactGlass_heavy_002',
  'impactPunch_medium_000', 'bong_001', 'pluck_002',
  'confirmation_001', 'error_004', 'click_002', 'select_002',
];

(function () {
  const r = (key, label, min, max, step, unit) => ({ key, label, type: 'range', min, max, step, unit: unit || '' });
  const c = (key, label) => ({ key, label, type: 'color' });
  const s = (key, label, options) => ({ key, label, type: 'select', options });

  window.ROLL_TUNING_SCHEMA = [
    { group: 'Stakes scaling', items: [
      r('stakesCurve', 'Stakes curve (1 = linear, higher = saves drama for high levels)', 0.5, 3, 0.1),
      r('revealScaleMax', 'Reveal size at +15 vs +1', 1, 4, 0.1, 'x'),
    ] },
    { group: 'Build-up', items: [
      r('absorbMs', 'Materials fly in', 0, 1500, 50, 'ms'),
      r('buildupMsAtPlus1', 'Build-up length at +1', 500, 6000, 100, 'ms'),
      r('buildupMsAtPlus15', 'Build-up length at +15', 2000, 15000, 250, 'ms'),
      c('buildupGlowColor', 'Build-up glow colour'),
      r('buildupGlowMax', 'Glow strength at the end', 0, 12, 0.5),
      r('buildupPulseStartHz', 'Pulse rate at the start', 0.2, 5, 0.1, 'Hz'),
      r('buildupPulseEndHz', 'Pulse rate at the end', 1, 15, 0.5, 'Hz'),
      r('buildupMotes', 'Sparks drawn in', 0, 3, 0.1, 'x'),
      r('buildupShakePx', 'Item tremble at +15', 0, 10, 0.5, 'px'),
      r('buildupPitchStart', 'Sound pitch at the start', 0.5, 1.5, 0.05, 'x'),
      r('buildupPitchEnd', 'Sound pitch at the end', 0.8, 2.5, 0.05, 'x'),
      r('hitchMs', 'Held breath before the reveal', 0, 1200, 20, 'ms'),
    ] },
    { group: 'Success', items: [
      r('sweepMs', 'Sweep left to right', 200, 2000, 50, 'ms'),
      c('sweepColor', 'Sweep colour'),
      r('sweepAngle', 'Sweep band angle', -45, 45, 1, 'deg'),
      r('convergeMs', 'Sparks converge', 150, 2000, 50, 'ms'),
      c('sealColor', 'Seal colour'),
      r('sealFlash', 'Seal flash brightness at +15', 0, 1, 0.05),
      r('sealSparkles', 'Seal burst size', 0, 3, 0.1, 'x'),
      r('sealShake', 'Seal camera shake at +15', 0, 0.03, 0.001),
    ] },
    { group: 'Failure', items: [
      r('chokeMs', 'Glow sputters out', 100, 1500, 50, 'ms'),
      c('dustColor', 'Dust colour'),
      r('dustAmount', 'Dust amount', 0, 3, 0.1, 'x'),
      r('dustMs', 'Dust lifetime', 400, 4000, 100, 'ms'),
      r('degradeGrey', 'Item greys out by', 0, 1, 0.05),
      r('resetTickMs', 'Reset count-down step', 20, 300, 10, 'ms'),
      r('darkAlphaAtPlus1', 'Darkness at +1', 0, 1, 0.05),
      r('darkAlphaAtPlus15', 'Darkness at +15', 0, 1, 0.05),
      r('darkInMs', 'Darkness fades in', 100, 2000, 50, 'ms'),
      r('darkHoldMs', 'Darkness holds', 0, 5000, 100, 'ms'),
      r('darkOutMs', 'Darkness lifts', 100, 3000, 50, 'ms'),
      s('darkScope', 'What goes dark', [['page', 'Whole page around the box'], ['box', 'Only the game area']]),
    ] },
    { group: 'Destruction', items: [
      r('crackStages', 'Crack stages', 1, 6, 1),
      r('crackStageMs', 'Time per crack stage', 150, 1500, 50, 'ms'),
      r('shardCount', 'Shards', 6, 30, 1),
      r('shatterMs', 'Shards fly for', 400, 3000, 100, 'ms'),
      r('shatterShake', 'Shatter camera shake at +15', 0, 0.04, 0.001),
    ] },
    { group: 'Rubber Duck save', items: [
      r('duckFlyMs', 'Duck flies to the item', 150, 1500, 50, 'ms'),
      r('duckHoldMs', 'Duck takes the hit for', 200, 2500, 50, 'ms'),
      r('duckDarkFactor', 'Darkness vs a normal failure', 0, 1, 0.05, 'x'),
    ] },
    { group: 'Quick roll and result', items: [
      r('quickRollMs', 'Quick roll length', 300, 2000, 50, 'ms'),
      r('quickResultHoldMs', 'Quick roll result stays on screen', 300, 4000, 100, 'ms'),
      r('resultHoldMs', 'Result stays on screen', 500, 5000, 100, 'ms'),
      r('bannerInMs', 'Banner entrance', 100, 1500, 20, 'ms'),
      r('bannerInReducedMs', 'Banner fade-in (reduced motion)', 100, 1500, 20, 'ms'),
      r('successSettleMs', 'Pause after the success banner', 0, 2000, 50, 'ms'),
      r('failureSettleMs', 'Pause after a failure', 0, 2000, 50, 'ms'),
      r('resetPauseMs', 'Pause before the reset count-down', 0, 1500, 50, 'ms'),
      r('crackDelayMs', 'Pause before the first crack', 0, 1500, 50, 'ms'),
      r('duckSettleMs', 'Pause after the SAVED banner', 0, 2000, 50, 'ms'),
    ] },
    { group: 'Reduced motion', items: [
      r('reducedBuildupScale', 'Build-up length vs full motion (still scales with the target)', 0.3, 1, 0.05, 'x'),
    ] },
    { group: 'Glow tiers', items: [
      c('tier1Color', 'Tier 1 (+7 to +9)'),
      c('tier2Color', 'Tier 2 (+10 to +12)'),
      c('tier3Color', 'Tier 3 (+13 and +14)'),
      c('tier4Color', 'Tier 4 (+15)'),
      r('tierGlowStrength', 'Tier glow strength', 0, 3, 0.1, 'x'),
    ] },
    { group: 'Sounds', items: [
      r('masterVolume', 'Volume', 0, 1, 0.05),
      s('sfxBuildup', 'Build-up (loops, pitch rises)', ['forceField_000', 'forceField_002', 'spaceEngineLow_002', 'engineCircular_000']),
      s('sfxSweep', 'Success sweep', ['phaserUp3', 'zapThreeToneUp', 'maximize_008', 'none']),
      s('sfxSeal', 'Success seal (impact)', ['impactBell_heavy_000', 'impactBell_heavy_002', 'impactMetal_heavy_001', 'none']),
      s('sfxChime', 'Success chime (+1 to +9)', ['powerUp7', 'powerUp2', 'powerUp11', 'threeTone2', 'confirmation_004', 'none']),
      s('sfxJingle', 'Success jingle (+10 to +15, D208)', ['jingles_STEEL07', 'jingles_SAX07', 'jingles_PIZZI07', 'jingles_STEEL01', 'none']),
      s('sfxFailure', 'Failure (low, heavy)', ['lowFrequency_explosion_000', 'lowFrequency_explosion_001', 'lowDown', 'phaserDown3']),
      s('sfxDust', 'Dust puff', ['impactSoft_heavy_001', 'explosionCrunch_000', 'none']),
      s('sfxResetTick', 'Level counting down', ['tick_002', 'click_003', 'none']),
      s('sfxCrack', 'Crack', ['impactGlass_light_000', 'impactGlass_light_002', 'glass_001']),
      s('sfxShatter', 'Shatter', ['impactGlass_heavy_000', 'impactGlass_heavy_002', 'explosionCrunch_000']),
      s('sfxDuck', 'Duck takes the hit', ['impactPunch_medium_000', 'bong_001', 'impactSoft_heavy_001']),
      s('sfxDuckPop', 'Duck pops', ['pluck_002', 'bong_001', 'none']),
      s('sfxQuickSuccess', 'Quick roll success', ['confirmation_001', 'confirmation_004', 'powerUp2']),
      s('sfxQuickFail', 'Quick roll failure', ['error_004', 'phaserDown3', 'lowDown']),
    ] },
  ];

  const STORE_KEY = 'marrowbyteale.rollPrototype.tuning';
  // The key before the rename to Marrowby & Teale (D230). Its value is read once, when the
  // new key is absent, and copied to the new key; reset() clears both.
  const OLD_STORE_KEY = 'destiny.rollPrototype.tuning';

  function load() {
    let saved = {};
    try {
      let raw = localStorage.getItem(STORE_KEY);
      if (raw === null) {
        raw = localStorage.getItem(OLD_STORE_KEY);
        if (raw !== null) { try { localStorage.setItem(STORE_KEY, raw); } catch (e) { /* storage full */ } }
      }
      saved = JSON.parse(raw || '{}') || {};
    } catch (e) { saved = {}; }
    const values = Object.assign({}, window.ROLL_TUNING_DEFAULTS);
    for (const k of Object.keys(saved)) {
      if (Object.prototype.hasOwnProperty.call(values, k) && typeof saved[k] === typeof values[k]) values[k] = saved[k];
    }
    return values;
  }

  window.RollTuning = {
    values: load(),
    set(key, value) {
      this.values[key] = value;
      this.save();
    },
    save() {
      const diff = {};
      for (const k of Object.keys(this.values)) {
        if (this.values[k] !== window.ROLL_TUNING_DEFAULTS[k]) diff[k] = this.values[k];
      }
      try { localStorage.setItem(STORE_KEY, JSON.stringify(diff)); } catch (e) { /* storage unavailable */ }
    },
    reset() {
      this.values = Object.assign({}, window.ROLL_TUNING_DEFAULTS);
      try { localStorage.removeItem(STORE_KEY); localStorage.removeItem(OLD_STORE_KEY); } catch (e) { /* storage unavailable */ }
    },
    // 0 at +1, 1 at +15, shaped by stakesCurve.
    stakes(target) {
      const lin = Math.max(0, Math.min(1, (target - 1) / 14));
      return Math.pow(lin, this.values.stakesCurve);
    },
    blend(a, b, s) { return a + (b - a) * s; },
    color(key) { return parseInt(String(this.values[key]).replace('#', ''), 16); },
  };
})();
