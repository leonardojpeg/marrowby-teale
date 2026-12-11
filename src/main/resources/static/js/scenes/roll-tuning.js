// Marrowby & Teale enhancement roll: every feel knob in one place (design §13.3).
//
// Ported from prototypes/enhancement-roll/js/tuning.js (design §13.6). ROLL_TUNING_DEFAULTS are the values the
// author approved by hand in the prototype, copied unchanged; retuning the roll changes only this file. The tuning
// panel, its schema and its localStorage overrides stay on the prototype page, so every player sees these values.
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

window.RollTuning = {
  values: Object.freeze(Object.assign({}, window.ROLL_TUNING_DEFAULTS)),
  // 0 at +1, 1 at +15, shaped by stakesCurve.
  stakes(target) {
    const lin = Math.max(0, Math.min(1, (target - 1) / 14));
    return Math.pow(lin, this.values.stakesCurve);
  },
  blend(a, b, s) { return a + (b - a) * s; },
  color(key) { return parseInt(String(this.values[key]).replace('#', ''), 16); },
};
