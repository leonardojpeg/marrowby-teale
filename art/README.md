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
- **Blender 5.3** (D242, which replaces the 4.5 LTS pin of design §2 and A-05; installed by the author) for
  `render.py`, run headless only. Each render records the exact Blender version in `art/outputs.json` (§8.7
  "Versions").
- **Kenney packs** are downloaded one ZIP at a time, only when a task needs the pack, from the pack's own download
  link (D205). ZIPs and their extracted files go to `art/vendor/kenney/<pack>-<version>/`, which `art/.gitignore`
  keeps out of git. Only the files actually used are committed, with the pack's licence file in `art/licenses/`.

## Tools

| Tool | Command | Added by |
|---|---|---|
| `assemble_portraits.py` | `python art/tools/assemble_portraits.py <character> [<expression> …]`: assembles the expressions of `art/portraits/<character>.json` (all of them when none is named), writes each `output` path and records it in `art/outputs.json` | P9-12 (on `main`) |
| `render.py` | `blender --background --python art/tools/render.py -- <job>`: renders one job through the rig in `art/rig/rig.py` and records each written PNG in `art/outputs.json`. Jobs: `pilot-tile` (one City Kit (Roads) tile, `static/images/campus/tiles/road-straight.png`); `measure` writes nothing and prints the values recorded in `art/rig/measurements.md` | P9-02 |
| `build_manifest.py` | `python art/tools/build_manifest.py`: writes `src/main/resources/static/maps/campus.json` from `art/scenes/campus.json`, the rendered files and the seed's chapter files | P9-03a |
| `pack_sheets.py` | packs each walking character's frames into one PNG atlas in Phaser's JSON-hash format; P9-09 adds its command line here | P9-09 |

`assemble_portraits.py` writes the local Python version into the `python` field of each entry it touches. When a
re-run changes only those fields, revert them with `git checkout art/outputs.json`.

## `art/sources.json`

One object keyed by source id, keys in sorted order: `{"sources": {"<source id>": {…}}}`. Every source has a
`kind` and a `name`; the other fields depend on the kind.

| Kind | Fields as committed |
|---|---|
| `kenney-pack` | `name`, `author`, `pageUrl`, `version` (and `versionNote` when the pack carries no version number), `license`, `licenseFile` (the copy in `art/licenses/`), `zipFile`, `zipSha256`, `downloaded` (date), `committedUnder` (the folder that holds the committed files, for example `art/parts/kenney-modular-characters/`; left out when only the licence is committed), `files`: one `{"path", "sha256"}` per file taken from the ZIP, with `path` relative to the ZIP root, plus `committedAs` when the file is committed under another path (the licence) |
| `other-cc0` | the same fields as `kenney-pack`, for a CC0 file that is not from Kenney (the rubber-duck squeak, §8.7). No entry yet |
| `drawn` | `name`, `sourceFile`: the file under `art/` the prop is drawn from (for example `art/portraits/props/gerald.json`) |
| `blender-job` | `name`, `job` (the `render.py` job), `command`, `rig` (`art/rig/rig.py`), `scene` (the scene file, when the job reads one), `models`: one `"<source id>:<path inside the pack ZIP>"` per model rendered (or an `art/models/*.blend` path), `sources`: the ids of the packs those models come from |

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

Rendered outputs (written by `render.py`) carry `sources` and `tool` as above, and instead of `recipe`, `python`
and `pillow` (§8.7 "Versions"):

| Field | Contents |
|---|---|
| `job` | the `render.py` job that wrote the file |
| `rig`, `rigSha256` | the rig file and its SHA-256 at render time, so a changed rig shows in the entry |
| `blender` | the exact Blender version it was rendered with, for example `5.3.0` |

A re-render with the same rig, models and Blender version writes a byte-identical PNG (`rig.render_to` drops the
render-time metadata Cycles writes), so its entry does not change.

## Provenance files are append-only

`art/sources.json`, `art/outputs.json` and `CREDITS.md` gain entries from many art tasks. A task adds its own
entries and never rewrites another's. Tasks may build in parallel but merge one at a time: each rebases on `main`,
re-adds its own entries (JSON keys in sorted order, one `CREDITS.md` row per pack) and, from P9-04 on, re-runs
`./mvnw test -Dtest=CreditsTest` before merging.
