# Rig measurements (P9-02)

D204 fixes the camera and the canvas but asks for the exact values to be measured on real Kenney files before the
first render (design §8.7 "Rendering"). This file records those measurements, the values `art/rig/rig.py` takes
from them, and the check of the pilot tile.

- **Pack:** Kenney City Kit (Roads) 2.2 (`License.txt`: "City Kit Roads (2.2)", created 10-10-2026), downloaded
  2026-12-11 from https://kenney.nl/assets/city-kit-roads, one ZIP, `kenney_city-kit-roads.zip`, SHA-256
  `374a4552115cbd11b4ec5c930ee31a533562dc78a09af249a655d03f7ea3b959` (D205). Extracted to the git-ignored
  `art/vendor/kenney/city-kit-roads-2.2/`; the files read are listed with their SHA-256 under
  `kenney-city-kit-roads` in `art/sources.json`.
- **Blender:** 5.3.0 (hash 02f0899d78e3, built 2026-11-10), headless (D242).
- **Python and Pillow** for the diamond check: Python 3.14.4, Pillow 13.0.0 (`art/tools/requirements.txt`).

## How the values were measured

```
blender --background --python art/tools/render.py -- measure
```

prints every value below from the pack's own files: the glTF models (`Models/GLB format/*.glb`), their texture
(`Models/GLB format/Textures/colormap.png`) and the pack's preview of `tile-high` (`Previews/tile-high.png`). Its
output on 2026-12-11 (Blender 5.3.0):

```
== unit size and anchor (glTF models, Blender units, Z up)
road-straight: objects 1 origin (0.0, 0.0, 0.0) x -0.5000..0.5000 y -0.5000..0.5000 z 0.0000..0.0200
road-square: objects 1 origin (0.0, 0.0, 0.0) x -0.5000..0.5000 y -0.5000..0.5000 z 0.0000..0.0200
road-crossroad: objects 1 origin (0.0, 0.0, 0.0) x -0.5000..0.5000 y -0.5000..0.5000 z 0.0000..0.0200
road-bend: objects 1 origin (0.0, 0.0, 0.0) x -0.5000..0.5000 y -0.5000..0.5000 z 0.0000..0.0200
tile-low: objects 1 origin (0.0, 0.0, 0.0) x -0.5000..0.5000 y -0.5000..0.5000 z 0.0000..0.0200
tile-high: objects 1 origin (0.0, 0.0, 0.0) x -0.5000..0.5000 y -0.5000..0.5000 z 0.0000..0.2500
== orthographic scale and anchor derived from the unit size
tile units 1.0 diagonal 1.4142 -> ortho scale 5.6569 (90.510 px per unit)
tile centre 310 px from top -> camera shift_y 0.10547
== face brightness (Previews/tile-high.png, mean of each face window)
top: window (26, 20, 41, 29) rgb (169.8, 178.2, 209.2) ratio to top r 1.000 g 1.000 b 1.000 mean 1.000
left: window (20, 40, 27, 44) rgb (121.3, 130.3, 195.2) ratio to top r 0.714 g 0.731 b 0.933 mean 0.802
right: window (47, 37, 50, 41) rgb (107.0, 104.5, 177.0) ratio to top r 0.630 g 0.586 b 0.846 mean 0.697
tile-high texture colours by face normal: (-1.0, 0.0, 0.0) #a0a8c9, (0.0, -1.0, 0.0) #a0a8c9, (0.0, 0.0, -1.0) #a0a8c9, (0.0, 0.0, 1.0) #a0a8c9, (0.0, 1.0, 0.0) #a0a8c9, (1.0, 0.0, 0.0) #a0a8c9
== palette
colormap 512x512, 1553 colours; flat swatches (at least 64 x 64 px in total):
  #000000 alpha 255: 49152 px
  #515566 alpha 255: 16384 px
  #ffc044 alpha 255: 12288 px
  #61cb8b alpha 255: 8192 px
  #666b80 alpha 255: 8192 px
  #8e95b3 alpha 255: 8192 px
  #ca707b alpha 255: 8192 px
  #38383d alpha 255: 4224 px
  #ff7e44 alpha 255: 4192 px
  #6794d9 alpha 255: 4160 px
  #b06041 alpha 255: 4160 px
  #cf534f alpha 255: 4160 px
  #868ba1 alpha 255: 4128 px
  #a0a8c9 alpha 255: 4128 px
  #f2bf99 alpha 255: 4128 px
  #f5c8f0 alpha 255: 4128 px
  #fde4c7 alpha 255: 4128 px
  #4f5260 alpha 255: 4096 px
  #a878e8 alpha 255: 4096 px
  #d0e8ff alpha 255: 4096 px
  #f1976c alpha 255: 4096 px
  #f378f0 alpha 255: 4096 px
  #ffffff alpha 255: 4096 px
road-straight top-face colours by area: #666b80 0.580, #bdc6ee 0.200, #515566 0.200, #8e95b3 0.020
road-square top-face colours by area: #666b80 0.360, #bdc6ee 0.360, #515566 0.280
tile-low top-face colours by area: #a0a8c9 1.000
```

## Measured values and what the rig takes from them

| Value | Measured | In `rig.py` |
|---|---|---|
| Unit size | Every flat Roads tile (`road-straight`, `road-square`, `road-crossroad`, `road-bend`, `tile-low`) is exactly 1 × 1 Blender units, 0.02 thick; `tile-high` is 0.25 high | `TILE_UNITS = 1.0` |
| Tile-centre anchor (model) | Each model's origin is the centre of its ground face: x and y run −0.5..0.5, z starts at 0 | the world origin is the anchor; the camera looks at it |
| Orthographic scale | The tile's diagonal is √2 units and must span 128 px of 512, so 512 / (128 / √2) = 4√2 = 5.6569 units across the canvas (90.51 px per unit) | `ORTHO_SCALE` (computed) |
| Tile-centre anchor (canvas) | Kenney's Tiled offset X −192, Y 170 (asset plan §4) puts the ground-level tile centre 310 px from the top, 54 px below the middle: shift Y = 54 / 512 = 0.10547 | `TILE_CENTRE_FROM_TOP_PX = 310`, `SHIFT_Y` (computed) |
| Tile diamond | 128 × 64 px for the ground face, plus 0.02 × cos 30° × 90.51 = 1.57 px of slab under it; checked on the render below | follows from the three rows above |
| Face brightness | On the pack's preview, top : left : right = 1.000 : 0.802 : 0.697 (mean of R, G and B); the three faces share one texture colour, `#a0a8c9`, so the difference is all lighting. The light comes from the front-left | `FACE_BRIGHTNESS = {"top": 1.00, "left": 0.80, "right": 0.70}` |
| Palette | The colormap is 512 × 512 px with 23 flat swatches (listed above; `#000000` is the unused area) and gradient strips between them. The pilot tile uses asphalt `#666b80`, kerb tops `#bdc6ee`, gutter `#515566` and the centre line `#8e95b3` | texture read with Closest interpolation, so every face keeps its exact swatch |

### Notes on the measurements

- **No isometric renders in the pack.** City Kit (Roads) 2.2 ships only 64 × 64 px previews, drawn at a slight
  angle off 45° (the left face of `tile-high` is wider than the right), plus two 918 × 515 scene images. So the
  angle and the tile size come from D204 and Kenney's own Tiled settings, and the previews give only the face
  brightness.
- **The preview's sides are tinted blue** (their blue channel keeps 0.93 and 0.85 of the top's, red and green drop
  to 0.59–0.73), and its top is about 1.05 times the texture colour. The rig uses one brightness factor per face on
  all three channels and keeps the top at exactly the texture colour, so the Standard view transform shows the
  palette unchanged (D204, D29). The tint is left out on purpose; a custom prop shaded by the same rig matches the
  Kenney models exactly, which is what D29 asks.
- **Emission and gamma.** The rig emits texture × factor in linear light, so the factor for an sRGB ratio r is
  r^2.2. A check render of `tile-high` through the rig (not committed) gave top `(160, 168, 201)` = `#a0a8c9`, left
  `(128, 134, 161)` and right `(111, 117, 141)`: ratios 1.000 : 0.800 : 0.698, the values in the table.
- **Shading and outlines.** Cycles on the CPU, 64 samples, seed 0, no denoising, no bounces, no world light; each
  face emits its colour, so there are no gradients, shadows or occlusion (flat shading, D204). The face factor uses
  the true (unsmoothed) normal, so the glTF custom normals cannot round a face. Freestyle is off (no outlines).
  Edges get Cycles' default 1.5 px Blackman-Harris pixel filter (no pixel-art filter, D29).
- **Byte-identical re-renders.** Cycles writes its render times into the PNG, so `rig.render_to` writes the pixels
  again without metadata. Two runs of `pilot-tile` gave the same SHA-256.
- **Measured later.** The Mini Characters scale and walk cycle (P9-09) and the pivot of a tall building sprite
  (P9-03b) are measured by the tasks that first use them, with the same rig.

## Pilot tile check (done-criterion)

```
blender --background --python art/tools/render.py -- pilot-tile
```

renders `road-straight` to `src/main/resources/static/images/campus/tiles/road-straight.png` (512 × 512 RGBA,
SHA-256 `5f9ea483b76e440813730bdcf34d0f5aaad85b9559384aca062a89492c8690cc`, Blender 5.3.0) and records it in
`art/outputs.json`. This Pillow script finds the diamond's corners:

```python
"""Finds the corners of a rendered tile's diamond (art/rig/measurements.md, P9-02 done-criterion)."""
import sys
from collections import Counter

from PIL import Image

path = sys.argv[1]
image = Image.open(path)
print(f"{path}: {image.width}x{image.height} {image.mode}")
alpha = image.getchannel("A")
width, height = image.size
opaque = [(x, y) for y in range(height) for x in range(width) if alpha.getpixel((x, y)) >= 128]
xs = [x for x, _ in opaque]
ys = [y for _, y in opaque]
left, right, top, bottom = min(xs), max(xs), min(ys), max(ys)


def rows_at(column):
    found = [y for x, y in opaque if x == column]
    return min(found), max(found)


def cols_at(row):
    found = [x for x, y in opaque if y == row]
    return min(found), max(found)


print(f"opaque pixels (alpha >= 128): {len(opaque)}; bounding box x {left}..{right} y {top}..{bottom}")
print(f"left corner   x {left}  rows {rows_at(left)}")
print(f"right corner  x {right}  rows {rows_at(right)}")
print(f"top corner    y {top}  columns {cols_at(top)}")
print(f"bottom corner y {bottom}  columns {cols_at(bottom)}")
diamond_width = right - left + 1
silhouette_height = bottom - top + 1
print(f"diamond width {diamond_width} px; silhouette height {silhouette_height} px "
      f"(top face {diamond_width / 2:.0f} px plus the slab)")
centre_x = (left + right + 1) / 2
ground_centre_y = bottom + 1 - diamond_width / 4  # the ground-level bottom corner minus half the 2:1 diamond height
print(f"tile centre (ground level): x {centre_x:.1f} px, y {ground_centre_y:.1f} px from the top")
colours = Counter(image.getpixel(p)[:3] for p in opaque if alpha.getpixel(p) == 255)
print("most common opaque colours: " + ", ".join("#%02x%02x%02x %d" % (c + (n,)) for c, n in colours.most_common(6)))
```

Its output (`python check_diamond.py src/main/resources/static/images/campus/tiles/road-straight.png`, Python
3.14.4, Pillow 13.0.0):

```
src/main/resources/static/images/campus/tiles/road-straight.png: 512x512 RGBA
opaque pixels (alpha >= 128): 4263; bounding box x 192..319 y 277..341
left corner   x 192  rows (308, 309)
right corner  x 319  rows (308, 309)
top corner    y 277  columns (254, 257)
bottom corner y 341  columns (255, 256)
diamond width 128 px; silhouette height 65 px (top face 64 px plus the slab)
tile centre (ground level): x 256.0 px, y 310.0 px from the top
most common opaque colours: #666b80 1691, #bdc6ee 441, #515566 427, #676c81 213, #656a7f 187, #525667 76
```

The diamond is 128 px wide (x 192 to 319, centred on x 256) and its left and right corners sit on the same rows, so
the camera turns 45° about Z with no roll (Y 0°). The silhouette is 65 px high: the 64 px ground face plus the 1.57 px slab, as
predicted. The ground-level tile centre is 310 px from the top, as §8.7 asks. The most common colours are the
palette swatches of the table above, unchanged: the Standard view transform and the top factor of 1.00 keep them.
