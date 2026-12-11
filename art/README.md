# Art pipeline

The art of Marrowby & Teale is made by the tools in `art/tools/` from Kenney's CC0 packs and a few props drawn for
the game (design §8.7, D204–D208). The rendered and assembled files are committed, so building or running the
application needs none of these tools.

## Toolchain

- **Python 3 with Pillow 13.0.0** (`art/tools/requirements.txt`) for `assemble_portraits.py`, `pack_sheets.py` and
  `build_manifest.py`. Install it into a virtual environment outside the repository:

  ```
  python -m venv <dir>\venv
  <dir>\venv\Scripts\python -m pip install -r art/tools/requirements.txt
  ```

  Run every tool below with that environment's `python`, from the repository root.
- **Blender** for `render.py`, run headless only. Design §2 names Blender 4.5 LTS; the author's machine has
  Blender 5.3, and each render records the Blender version it used in `art/outputs.json` (§8.7 "Versions").
- **Kenney packs** are downloaded one ZIP at a time, only when a task needs the pack, from the pack's own download
  link (D205). ZIPs and their extracted files go to `art/vendor/kenney/<pack>-<version>/`, which `art/.gitignore`
  keeps out of git. Only the files actually used are committed, with the pack's licence file in `art/licenses/`.

## Tools

| Tool | Command | Added by |
|---|---|---|
| `assemble_portraits.py` | `python art/tools/assemble_portraits.py <character> [<expression> …]`: assembles the expressions of `art/portraits/<character>.json` (all of them when none is named), writes each `output` path and records it in `art/outputs.json` | P9-12 (on `main`) |
| `render.py` | `blender --background --python art/tools/render.py -- <job>`: renders one job through the rig in `art/rig/rig.py` (the first job is `pilot-tile`) | P9-02 |
| `build_manifest.py` | `python art/tools/build_manifest.py`: writes `src/main/resources/static/maps/campus.json` from `art/scenes/campus.json`, the rendered files and the seed's chapter files | P9-03a |
| `pack_sheets.py` | packs each walking character's frames into one PNG atlas in Phaser's JSON-hash format; P9-09 adds its command line here | P9-09 |

`assemble_portraits.py` writes the local Python version into the `python` field of each entry it touches. When a
re-run changes only those fields, revert them with `git checkout art/outputs.json`.

## `art/sources.json`

One object keyed by source id, keys in sorted order: `{"sources": {"<source id>": {…}}}`. Every source has a
`kind` and a `name`; the other fields depend on the kind.

| Kind | Fields as committed |
|---|---|
| `kenney-pack` | `name`, `author`, `pageUrl`, `version` (and `versionNote` when the pack carries no version number), `license`, `licenseFile` (the copy in `art/licenses/`), `zipFile`, `zipSha256`, `downloaded` (date), `committedUnder` (the folder that holds the committed files, for example `art/parts/kenney-modular-characters/`), `files`: one `{"path", "sha256"}` per file taken from the ZIP, with `path` relative to the ZIP root, plus `committedAs` when the file is committed under another path (the licence) |
| `other-cc0` | the same fields as `kenney-pack`, for a CC0 file that is not from Kenney (the rubber-duck squeak, §8.7). No entry yet |
| `drawn` | `name`, `sourceFile`: the file under `art/` the prop is drawn from (for example `art/portraits/props/gerald.json`) |
| `blender-job` | a render job of `render.py`, with its scene and model files. No entry yet; P9-02 adds the first and documents its fields here |

`kenney-pack` and `other-cc0` sources each need a row in `CREDITS.md`. `drawn` and `blender-job` sources are
Marrowby & Teale's own and need none, although a `blender-job` that uses Kenney models lists those packs as its
sources.

## `art/outputs.json`

One object keyed by output path, keys in sorted order: `{"outputs": {"<path>": {…}}}`. It has an entry for every
file under `src/main/resources/static/images/` and `static/sounds/`, and for the pilot portrait under
`art/portraits/pilot/`. The portrait entries as committed carry:

| Field | Contents |
|---|---|
| `sources` | the ids of the `art/sources.json` entries the file was made from |
| `recipe` | the recipe and expression, for example `art/portraits/ruth.json#neutral` |
| `tool` | the tool that wrote the file |
| `python`, `pillow` | the Python and Pillow versions it ran with |
| `sha256` | the SHA-256 of the committed file |

Rendered outputs also record the rig and the Blender version they were rendered with (§8.7 "Versions"); P9-02
adds the first such entry and documents its fields here.

## Provenance files are append-only

`art/sources.json`, `art/outputs.json` and `CREDITS.md` gain entries from many art tasks. A task adds its own
entries and never rewrites another's. Tasks may build in parallel but merge one at a time: each rebases on `main`,
re-adds its own entries (JSON keys in sorted order, one `CREDITS.md` row per pack) and, from P9-04 on, re-runs
`./mvnw test -Dtest=CreditsTest` before merging.
