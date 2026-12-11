# Credits

Marrowby & Teale's art comes from Kenney's CC0 packs, plus a few props drawn for it in the same flat style (design §8.7).
Each Kenney pack was downloaded once from its own page on kenney.nl (D205), and only the files actually used are
committed. Every pack's own licence file is in `art/licenses/`; `art/sources.json` lists every file taken from each
pack with its SHA-256, and `art/outputs.json` records which sources each shipped image was made from.

## Kenney packs (all CC0 1.0, https://creativecommons.org/publicdomain/zero/1.0/)

| Pack | URL | Licence | Used for |
|---|---|---|---|
| City Kit (Roads) 2.2 | https://kenney.nl/assets/city-kit-roads | CC0 1.0 (`art/licenses/kenney-city-kit-roads.txt`) | Road tiles of the campus, rendered through the Blender rig (`static/images/campus/tiles/`); its models and preview set the rig's measured values (`art/rig/measurements.md`) |
| Modular Characters (released 2014-10-13) | https://kenney.nl/assets/modular-characters | CC0 1.0 (`art/licenses/kenney-modular-characters.txt`) | Heads, hair, shirts, sleeves and face parts of the 12 dialogue portraits (`static/images/portraits/`) |
| Particle Pack (1.1) | https://kenney.nl/assets/particle-pack | CC0 1.0 (`static/images/licenses/particle-pack-License.txt`) | Glows, sparks, the seal ring and emblem and the purple dust of the enhancement roll (`static/images/fx/`) |
| UI Pack (2.0) | https://kenney.nl/assets/ui-pack | CC0 1.0 (`static/images/licenses/ui-pack-License.txt`) | Fuse and Quick roll buttons, material slots (`static/images/ui/button_*.png`, `slot.png`) |
| Game Icons | https://kenney.nl/assets/game-icons | CC0 1.0 (`static/images/licenses/game-icons-License.txt`) | Mute toggle (`static/images/ui/audioOn.png`, `audioOff.png`) |
| Furniture Kit (2.0) | https://kenney.nl/assets/furniture-kit | CC0 1.0 (`static/images/licenses/furniture-kit-License.txt`) | Keyboard render (`static/images/items/kenney_keyboard.png`), kept as alternative item art |
| Food Kit (2.0) | https://kenney.nl/assets/food-kit | CC0 1.0 (`static/images/licenses/food-kit-License.txt`) | Mug render (`static/images/items/kenney_mug.png`), the art of mug items in the alchemy box |
| Sci-Fi Sounds (1.0) | https://kenney.nl/assets/sci-fi-sounds | CC0 1.0 (`static/images/licenses/sci-fi-sounds-License.txt`) | Build-up loop, failure, dust and shatter sounds (`static/sounds/`) |
| Digital Audio | https://kenney.nl/assets/digital-audio | CC0 1.0 (`static/images/licenses/digital-audio-License.txt`) | Sweep, success chime, failure and quick-roll sounds (`static/sounds/`) |
| Interface Sounds (1.0) | https://kenney.nl/assets/interface-sounds | CC0 1.0 (`static/images/licenses/interface-sounds-License.txt`) | Clicks, reset count-down, crack, duck and quick-roll sounds (`static/sounds/`) |
| Impact Sounds (1.0) | https://kenney.nl/assets/impact-sounds | CC0 1.0 (`static/images/licenses/impact-sounds-License.txt`) | Seal impact, dust, cracks, shatter and duck-hit sounds (`static/sounds/`) |
| Music Jingles | https://kenney.nl/assets/music-jingles | CC0 1.0 (`static/images/licenses/music-jingles-License.txt`) | Success jingle at +10 to +15 only, D208 (`static/sounds/jingles_*.ogg`) |

The roll's assets are copied unchanged from the approved prototype (`prototypes/enhancement-roll/`, whose
`CREDITS.md` lists every file taken from each pack); the keyboard, Coffee Beans, Lucky Commit and Rubber Duck icons
of the alchemy box are drawn in code (`static/js/scenes/roll-art.js`).

## Other sources

Sources that are not Kenney packs, such as the word lists and sounds from other CC0 collections, each under its own licence.

| Source | URL | Licence | Used for |
|---|---|---|---|
| Phaser 3.90.0 (npm `phaser`, `dist/phaser.min.js`) | https://phaser.io | MIT (`static/vendor/phaser-3.90.0/LICENSE.md`) | The alchemy box's renderer (`static/vendor/phaser-3.90.0/phaser.min.js`) |

## Drawn for Marrowby & Teale

The portraits' signature props (glasses, Gerald the duck, the cardigan, fleece, vest, blazer, lanyards and badges,
the biscuit tin, the phone, the coffee, hands, beard and hair details, and some expression parts) are drawn as flat
vector shapes in `art/portraits/props/` and assembled by `art/tools/assemble_portraits.py`. They are Marrowby & Teale's own.
