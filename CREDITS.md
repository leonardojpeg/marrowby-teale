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

## Other sources

Sources that are not Kenney packs, such as the word lists and sounds from other CC0 collections, each under its own licence.

| Source | URL | Licence | Used for |
|---|---|---|---|

## Drawn for Marrowby & Teale

The portraits' signature props (glasses, Gerald the duck, the cardigan, fleece, vest, blazer, lanyards and badges,
the biscuit tin, the phone, the coffee, hands, beard and hair details, and some expression parts) are drawn as flat
vector shapes in `art/portraits/props/` and assembled by `art/tools/assemble_portraits.py`. They are Marrowby & Teale's own.
