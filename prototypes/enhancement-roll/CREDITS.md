# Credits

Every asset is vendored in this folder; nothing is loaded from the internet at runtime.
Each Kenney pack was downloaded once from its own page on kenney.nl (D205), and only the
files listed here were copied in. The pack's own license file is in `assets/licenses/`.

## Kenney packs (all CC0 1.0, https://creativecommons.org/publicdomain/zero/1.0/)

| Pack | URL | Files used | Used for |
|---|---|---|---|
| Particle Pack (1.1) | https://kenney.nl/assets/particle-pack | `assets/fx/*.png` (light_01, flare_01, star_04, star_06, spark_05, smoke_04, smoke_08, circle_05, magic_02, twirl_02, dirt_02; transparent versions) | Glows, sparks, the seal ring and emblem, purple dust |
| UI Pack (2.0) | https://kenney.nl/assets/ui-pack | `assets/ui/button_yellow.png` (Yellow `button_rectangle_depth_gradient`), `assets/ui/button_grey.png` (Grey `button_rectangle_depth_flat`), `assets/ui/slot.png` (Grey `button_square_flat`) | Fuse and Quick roll buttons, material slots |
| Game Icons | https://kenney.nl/assets/game-icons | `assets/ui/audioOn.png`, `assets/ui/audioOff.png` (White, 1x) | Mute toggle |
| Furniture Kit (2.0) | https://kenney.nl/assets/furniture-kit | `assets/items/kenney_keyboard.png` (`Isometric/computerKeyboard_NE.png`) | Alternative item art |
| Food Kit (2.0) | https://kenney.nl/assets/food-kit | `assets/items/kenney_mug.png` (`Previews/mug.png`) | Alternative item art |
| Sci-Fi Sounds (1.0) | https://kenney.nl/assets/sci-fi-sounds | forceField_000, forceField_002, spaceEngineLow_002, engineCircular_000, lowFrequency_explosion_000, lowFrequency_explosion_001, explosionCrunch_000 | Build-up loop, failure, dust, shatter |
| Digital Audio | https://kenney.nl/assets/digital-audio | phaserUp3, zapThreeToneUp, powerUp2, powerUp7, powerUp11, threeTone2, lowDown, phaserDown3 | Sweep, success chime, failure, quick-roll failure |
| Interface Sounds (1.0) | https://kenney.nl/assets/interface-sounds | maximize_008, confirmation_001, confirmation_004, tick_002, click_002, click_003, select_002, glass_001, bong_001, pluck_002, error_004 | Sweep, clicks, reset count-down, crack, duck, quick roll |
| Impact Sounds (1.0) | https://kenney.nl/assets/impact-sounds | impactBell_heavy_000, impactBell_heavy_002, impactMetal_heavy_001, impactSoft_heavy_001, impactGlass_light_000, impactGlass_light_002, impactGlass_heavy_000, impactGlass_heavy_002, impactPunch_medium_000 | Seal impact, dust, cracks, shatter, duck hit |
| Music Jingles | https://kenney.nl/assets/music-jingles | jingles_STEEL07, jingles_SAX07, jingles_PIZZI07, jingles_STEEL01 (each under 2 s) | Success jingle at +10 to +15 only (D208) |

All sound files are the packs' original OGG files, renamed only by dropping the folder.

## Drawn in code

The mechanical keyboard, Coffee Beans, Lucky Commit and Rubber Duck icons, the sweep band
and the vignette are drawn at runtime in `js/art.js`, in Kenney's flat-shaded isometric
style (D29). Kenney's own keyboard and mug renders are 41 and 64 px wide, too small for the
item slot without blurring; they stay selectable as "Item art" for comparison. None of
the packs downloaded for this prototype has a rubber duck, coffee beans or a clover.

## Code

| Library | Version | License | File |
|---|---|---|---|
| Phaser | 3.90.0 (npm `phaser`, `dist/phaser.min.js`) | MIT | `vendor/phaser/phaser.min.js`, license in `vendor/phaser/LICENSE.md` |
