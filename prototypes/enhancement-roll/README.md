# Enhancement roll prototype

A standalone, hand-testable prototype of Marrowby & Teale's enhancement roll (Req 28, D95, D201): the
alchemy box, the Fuse build-up, and the success, failure, destruction and Rubber Duck reveals.
It exists so the author can judge the feel and give all his feedback in one go (Req 28.10).
There is no backend, no Spring code and no database. Phaser 3.90 with plain JavaScript, no
build step. Everything it loads (Phaser, art, sounds) is in this folder.

## Run it

```
cd prototypes/enhancement-roll
C:\Python314\python.exe serve.py
```

Then open http://127.0.0.1:8137/ in Chrome, Edge or Firefox. `python serve.py 9000` picks
another port. Stop it with Ctrl+C.

`serve.py` binds to **127.0.0.1 only**, so nothing outside this machine can reach it. The
address is fixed in the script on purpose. A server is needed because browsers refuse to
load the sound files from `file://`.

The page sends a Content-Security-Policy (as a `<meta>` tag, and as a header from
`serve.py`) that only allows this origin, so the browser itself blocks any request to
another host.

Sound starts after the first click on the page (browser autoplay rules).

The effects need WebGL. If the browser falls back to Phaser's Canvas renderer, a red notice
at the top of the panel says so, because the dust colour, the greying, the tinted glows and
the sweep clipping do not show there.

If your very first load shows a blank canvas, reload and please mention it in your feedback.
In a brand-new Chrome profile on this managed machine, the first load sometimes stalled
while Chrome installed the policy-forced extensions (see "Automated check"). Nobody has
checked whether your everyday profile does the same.

## What the controls do

**The alchemy box (left, the part being prototyped)**

- Item slot with the item and its glow tier (+7, +10, +13, +15; Req 10.9, D116).
- Current level, arrow, target level, and what a failure costs at this target.
- Material slots: Coffee Beans (count rises with the target), Lucky Commit and Rubber Duck.
  Click the Lucky Commit or Rubber Duck slot to add or remove it. The duck slot is inactive
  at +1 to +3, where a failure has no penalty.
- Success chance, with its breakdown (base, failstacks, Lucky Commit) and the failstacks.
- **Fuse** plays the full roll. **Quick roll** appears for targets +1 to +3 only (D132).

**Header**: **Sound on/off** mutes every sound and is remembered across reloads
(`localStorage` key `marrowbyteale.sound.muted`).

**Panel (right, prototype-only controls)**

- **Target level**: pick any target from +1 to +15 to see the stakes scaling (Req 28.8).
  Also restores a destroyed item. After a success at +15 it shows "+15 (max)"; pick
  "+14 → +15" to try +15 again.
- **Outcome**: *Random by the shown chance* (rolls with `crypto.getRandomValues`), *Force
  success* or *Force failure*. A failure follows the rules for the target: +1 to +3 keep the
  level, +4 to +9 reset to +0, +10 to +15 destroy the item; with a Rubber Duck in its slot
  (+4 and up) the duck takes the hit instead.
- **Lucky Commit / Rubber Duck** checkboxes mirror the slots. **Failstacks** sets the count.
- **Item art**: the drawn keyboard, or Kenney's own keyboard and mug renders for comparison.
- **Fuse**, **Quick roll**, **Restore item** (after a destruction).
- The line under the buttons shows the stakes value, build-up length and reveal size for
  the chosen target.
- **Skip animation** (or Esc) jumps to the end. The outcome is decided when Fuse is pressed,
  before anything animates, so skipping never changes it (Req 28.9).
- **Presets** set up a scenario and fuse at once: successes at +5, +7, +10, +13, +15,
  failures at +2 (keep), +6 and +9 (reset), destructions at +11 and +15, duck saves at +6
  and +12, and quick-roll success and failure.
- **Motion**: follow the system's reduced-motion setting, or force full or reduced motion
  to preview both.
- **Tuning**: a control for every main timing, colour, intensity and sound pick (the open
  feel choices below). A few small motion details, such as shake steps and fade lengths
  inside an effect, stay fixed in `js/scene.js`. Changes apply
  to the next roll and are remembered in this browser. **Copy tuning as JSON** copies the
  current values (and shows them in a text box) so they can be sent back as feedback;
  **Reset tuning to defaults** clears them. Picking a sound in a dropdown plays it.

Settings saved before the rename to Marrowby & Teale (D230) are kept. The `localStorage`
keys are now `marrowbyteale.sound.muted`, `marrowbyteale.rollPrototype.motion` and
`marrowbyteale.rollPrototype.tuning`. When one of them is absent, the page reads the old
key (`destiny.sound.muted`, `destiny.rollPrototype.motion` or
`destiny.rollPrototype.tuning`) once and copies its value to the new key. **Reset tuning
to defaults** clears the old tuning key too, so it cannot come back.

Keys: **F** Fuse, **Q** quick roll (only at targets +1 to +3; it does nothing above),
**Esc** skip.

## What plays

1. **Fuse**: the Coffee Beans (and Lucky Commit) fly into the item.
2. **Build-up** (Req 28.3): a glow starts on top of the item and intensifies; the pulse
   speeds up, sparks are drawn in, the item trembles near the end, and a looping sound rises
   in pitch. Longer for higher targets. Then a short held breath: the glow contracts and
   the sound cuts.
3. **Success** (Req 28.4): a bright band sweeps across the item from left to right, bright
   sparks and a ring converge onto it, then a flash, shockwave and burst seal in the new
   level, which is stamped in, and the new glow tier blooms. A jingle plays from +10 up (D208).
4. **Failure** (Req 28.5): the glow sputters out, a puff of purple dust bursts from the
   item, the item greys and sinks, the screen goes dark, and a low, heavy sound plays. A
   reset counts the level down to +0; at +1 to +3 the level shakes and stays.
5. **Destruction** (Req 28.6): the failure reveal, darker, then cracks spread across the
   item in stages and it shatters into shards.
6. **Rubber Duck save** (Req 28.7): the duck leaves its slot and throws itself in front of
   the item, the dust is pulled into the duck, the duck squashes and turns purple, then
   pops, with "−1 Rubber Duck" floating up. The item keeps its level.
7. **Quick roll** (+1 to +3): a short glow and a small reveal, no darkness.

Higher targets get a longer build-up and bigger reveals: more sparks and dust, a brighter
flash, a darker screen, more shake (Req 28.8).

**Reduced motion** keeps every reveal and its outcome text but drops the motion: no
trembling, flying sparks, shake, flying shards or bouncing text. The build-up keeps its
length, so it still grows with the target (shorten it with `reducedBuildupScale`). Dust
becomes a soft haze. Destruction shows the cracks at once, plays the shatter sound, and the
item breaks into the same shards, which part about 10 px and fade without flying, spinning
or shaking. The duck fades in front of the item instead of flying. Every sound still plays.

## Files

| Path | What |
|---|---|
| `index.html`, `css/style.css` | Page and panel |
| `js/tuning.js` | **Every feel knob**, with defaults and the panel schema |
| `js/rules.js` | Placeholder success-rate and cost tables, outcome rules |
| `js/art.js` | Keyboard and material icons drawn in code |
| `js/scene.js` | The alchemy box and every animation |
| `js/main.js` | Boot, panel wiring, mute, reduced motion |
| `serve.py` | Static server on 127.0.0.1 |
| `tools/check-in-browser.mjs` | Automated check in headless Chrome or Edge |
| `assets/`, `vendor/` | Kenney assets and Phaser, see `CREDITS.md` |

## Automated check

With the server running: `node tools/check-in-browser.mjs` (Node 22+, Chrome or Edge
installed). It plays every preset in full and reduced motion, a random roll and a skip,
checks mute and tuning across reloads, checks that the Canvas notice matches the renderer,
lists console errors and any request outside 127.0.0.1, and saves screenshots to `%TEMP%\enhancement-roll-shots`. It cannot judge feel
and it runs with audio muted. Both page loads, the cold first one and the measured one,
count towards the exit status; a stalled first load also records where the loader stopped.
The browser starts with `--disable-extensions`: on this managed machine, a fresh profile
installing the policy-forced extensions sometimes stalls the asset requests before they
reach the server. If the page ever sits on a blank canvas in a brand-new browser profile,
reload it.

## Open feel choices

Every pick below was made by the builder and should be judged by hand. "Panel" means the
Tuning panel group; the key is the entry in `js/tuning.js`.

**Timings**

| Choice | Default | Where |
|---|---|---|
| Build-up length at +1 and at +15 (D95 rejected 2 s as too thin) | 2.5 s and 8 s | Build-up: `buildupMsAtPlus1`, `buildupMsAtPlus15` |
| How the stakes grow between +1 and +15 | curve 1.3 (+4 ≈ 3.2 s, +10 ≈ 5.6 s) | Stakes scaling: `stakesCurve` |
| Materials flying into the item | 500 ms | Build-up: `absorbMs` |
| Glow pulse rate, start to end | 1.2 Hz to 7 Hz | Build-up: `buildupPulseStartHz`, `buildupPulseEndHz` |
| Held breath before the reveal | 300 ms | Build-up: `hitchMs` |
| Left-to-right sweep | 700 ms | Success: `sweepMs` |
| Sparks converging before the seal | 600 ms | Success: `convergeMs` |
| Glow sputtering out on failure | 450 ms | Failure: `chokeMs` |
| Dust lifetime | 1.6 s | Failure: `dustMs` |
| Reset counting down to +0 (vs an instant drop) | 90 ms per level | Failure: `resetTickMs` |
| Darkness fade in, hold, lift | 0.5 s, 1.4 s, 0.9 s | Failure: `darkInMs`, `darkHoldMs`, `darkOutMs` |
| Crack stages before the shatter | 3 × 500 ms | Destruction: `crackStages`, `crackStageMs` |
| Shards flying | 1.4 s | Destruction: `shatterMs` |
| Duck flight and the hit | 450 ms and 800 ms | Rubber Duck save: `duckFlyMs`, `duckHoldMs` |
| Quick roll length | 700 ms | Quick roll and result: `quickRollMs` |
| Result on screen after the reveal | 1.6 s | Quick roll and result: `resultHoldMs` |
| Quick-roll result on screen | 1 s | Quick roll and result: `quickResultHoldMs` |
| Banner entrance, full motion / reduced motion | 320 ms / 500 ms | Quick roll and result: `bannerInMs`, `bannerInReducedMs` |
| Pause after the SUCCESS / FAILED / SAVED banner | 400 ms / 600 ms / 500 ms | Quick roll and result: `successSettleMs`, `failureSettleMs`, `duckSettleMs` |
| Pause before the reset count-down | 350 ms | Quick roll and result: `resetPauseMs` |
| Pause between the dust and the first crack | 450 ms | Quick roll and result: `crackDelayMs` |
| Reduced-motion build-up length vs full motion | 1× (same length, still scales with the target) | Reduced motion: `reducedBuildupScale` |

**Colours**

| Choice | Default | Where |
|---|---|---|
| Build-up glow | `#8fd3ff` pale blue | Build-up: `buildupGlowColor` |
| Sweep band | `#ffffff` white | Success: `sweepColor` |
| Seal (sparks, flash, ring, level text) | `#ffd75e` gold | Success: `sealColor` |
| Dust | `#7b3fb0` purple | Failure: `dustColor` |
| Glow tiers +7 / +10 / +13 / +15 | `#5ec8ff` blue / `#b46bff` violet / `#ffb43c` orange-gold / `#fff3c4` pale gold cycling through the other tier colours | Glow tiers: `tier1Color` to `tier4Color` |
| Banner colours: FAILED, DESTROYED, SAVED | `#c9a6f0`, `#ff7b8f`, `#ffd43b` | `js/scene.js`, the `showBanner` calls |
| Crack lines | dark `#1b1024` with a pale violet `#d9b8ff` edge | `js/scene.js`, `drawCracks` |
| Item greying on failure | towards `#5d5a6e` | `js/scene.js`, `greyItem` |

**Intensity**

| Choice | Default | Where |
|---|---|---|
| Reveal size at +15 compared with +1 | 2× | Stakes scaling: `revealScaleMax` |
| Glow strength at the end of the build-up | 6 | Build-up: `buildupGlowMax` |
| Sparks drawn in during the build-up | 1× | Build-up: `buildupMotes` |
| Item tremble at +15 | 3 px | Build-up: `buildupShakePx` |
| Build-up sound pitch rise | 0.8× to 1.6× | Build-up: `buildupPitchStart`, `buildupPitchEnd` |
| Sweep band angle | −18° | Success: `sweepAngle` |
| Seal flash brightness at +15 | 0.85 | Success: `sealFlash` |
| Seal burst size | 1× | Success: `sealSparkles` |
| Camera shake on the seal / on the shatter at +15 | 0.004 / 0.012 | Success: `sealShake`; Destruction: `shatterShake` |
| Dust amount | 1× | Failure: `dustAmount` |
| How grey the item turns | 0.55 | Failure: `degradeGrey` |
| Darkness at +1 and at +15 | 0.45 and 0.85 | Failure: `darkAlphaAtPlus1`, `darkAlphaAtPlus15` |
| What goes dark: the whole page around the box, or only the game area | whole page | Failure: `darkScope` |
| Darkness during a duck save vs a normal failure | 0.5× | Rubber Duck save: `duckDarkFactor` |
| Number of shards | 14 | Destruction: `shardCount` |
| Reduced-motion shatter: how far the shards part, and their fade | 10 px over 900 ms | `js/scene.js`, `revealDestroy` (the `rm` branch) |
| Tier glow strength | 1× | Glow tiers: `tierGlowStrength` |
| Volume | 0.8 | Sounds: `masterVolume` |

**Sounds** (each dropdown in the Sounds group offers the alternatives listed)

| Moment | Default | Alternatives | Key |
|---|---|---|---|
| Build-up loop (pitch rises) | forceField_000 | forceField_002, spaceEngineLow_002, engineCircular_000 | `sfxBuildup` |
| Success sweep | phaserUp3 | zapThreeToneUp, maximize_008, none | `sfxSweep` |
| Success seal impact | impactBell_heavy_000 | impactBell_heavy_002, impactMetal_heavy_001, none | `sfxSeal` |
| Success chime, +1 to +9 | powerUp7 | powerUp2, powerUp11, threeTone2, confirmation_004, none | `sfxChime` |
| Success jingle, +10 to +15 (D208) | jingles_STEEL07 | jingles_SAX07, jingles_PIZZI07, jingles_STEEL01, none | `sfxJingle` |
| Failure, low and heavy | lowFrequency_explosion_000 | lowFrequency_explosion_001, lowDown, phaserDown3 | `sfxFailure` |
| Dust puff | impactSoft_heavy_001 | explosionCrunch_000, none | `sfxDust` |
| Level counting down on a reset | tick_002 | click_003, none | `sfxResetTick` |
| Crack | impactGlass_light_000 | impactGlass_light_002, glass_001 | `sfxCrack` |
| Shatter | impactGlass_heavy_000 | impactGlass_heavy_002, explosionCrunch_000 | `sfxShatter` |
| Duck takes the hit | impactPunch_medium_000 | bong_001, impactSoft_heavy_001 | `sfxDuck` |
| Duck pops | pluck_002 | bong_001, none | `sfxDuckPop` |
| Quick roll success / failure | confirmation_001 / error_004 | confirmation_004, powerUp2 / phaserDown3, lowDown | `sfxQuickSuccess`, `sfxQuickFail` |
| Fuse press and materials landing | select_002 and click_003 | (fixed) | `js/scene.js`, `playRoll` and `absorb` |

**Other picks**

- Item art: a keyboard drawn in code in Kenney's style, because Kenney's renders are too
  small for the slot (compare under Item art). The real item art may need Blender renders
  matched to Kenney (D29).
- The banner words SUCCESS, FAILED, DESTROYED and SAVED, and their subtitles.
- The duck's part in a save: flies in on an arc, squashes, turns purple, pops into yellow
  sparks, "−1 Rubber Duck" floats up.
- What the reduced-motion version keeps and drops (see "What plays").

## Rule questions for the design (not feel)

These came up while building; the prototype picks one answer so it can play, but the rule
belongs to the design.

- Is the Rubber Duck spent when the roll **succeeds**? The prototype keeps it in its slot.
- At +1 to +3 there is no penalty to cancel; the prototype does not let the duck be used there.
- The success-rate table, Coffee Bean costs, failstack bonus (+1 point each) and Lucky Commit
  bonus (+5 points) in `js/rules.js` are placeholders, not proposals.
- Failstacks carry over after a destruction (D73); the prototype keeps them.

## Not covered

The server-side roll, persistence, real inventory counts and the rest of the alchemy UI.
In the prototype the outcome is decided in the browser when Fuse is pressed; in the product
the server decides and saves it before the animation starts (Req 20.11, 28.9).
