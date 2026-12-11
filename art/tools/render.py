"""Render jobs through the one rig in art/rig/rig.py (design 8.7 "Rendering", D204).

Usage, from the repository root, headless:
    blender --background --python art/tools/render.py -- pilot-tile   # the rig pilot's City Kit (Roads) tile
    blender --background --python art/tools/render.py -- measure      # prints the values in art/rig/measurements.md

The Kenney packs are read from art/vendor/kenney/<pack>-<version>/ (git-ignored, D205). Each rendered PNG is
recorded in art/outputs.json with its source ids, the rig file and its SHA-256, the Blender version and the
PNG's SHA-256.
"""
import hashlib
import json
import math
import sys
from pathlib import Path

import bpy
import numpy

ROOT = Path(__file__).resolve().parents[2]
ART = ROOT / "art"
sys.path.insert(0, str(ART / "rig"))
import rig  # noqa: E402  (art/rig is not a package; the path is added above)

ROADS = ART / "vendor" / "kenney" / "city-kit-roads-2.2"
ROADS_MODELS = ROADS / "Models" / "GLB format"
STATIC = "src/main/resources/static"
PILOT_TILE = "road-straight"


def record_output(path, sources, job):
    """Writes the outputs.json entry of one rendered file, keys kept in sorted order."""
    outputs_file = ART / "outputs.json"
    outputs = json.loads(outputs_file.read_text(encoding="utf-8"))
    rig_file = ART / "rig" / "rig.py"
    sha256 = hashlib.sha256((ROOT / path).read_bytes()).hexdigest()
    outputs["outputs"][path] = {
        "sources": sources,
        "job": job,
        "tool": "art/tools/render.py",
        "rig": "art/rig/rig.py",
        "rigSha256": hashlib.sha256(rig_file.read_bytes()).hexdigest(),
        "blender": bpy.app.version_string,
        "sha256": sha256,
    }
    outputs["outputs"] = dict(sorted(outputs["outputs"].items()))
    outputs_file.write_text(json.dumps(outputs, indent=2) + "\n", encoding="utf-8", newline="\n")
    return sha256


def pilot_tile():
    """§8.7: the rig pilot renders one Roads tile, checked against the 128 x 64 diamond."""
    rig.build_scene()
    rig.import_model(ROADS_MODELS / f"{PILOT_TILE}.glb")
    output = f"{STATIC}/images/campus/tiles/{PILOT_TILE}.png"
    rig.render_to(ROOT / output)
    sha256 = record_output(output, ["blender-job-pilot-tile", "kenney-city-kit-roads"], "pilot-tile")
    print(f"{output} sha256 {sha256} blender {bpy.app.version_string}")


def _pixels(path):
    """An image file as a numpy array of rows from the top, RGBA bytes as stored (no colour conversion)."""
    image = bpy.data.images.load(str(path))
    width, height = image.size
    data = numpy.array(image.pixels[:], dtype=numpy.float64).reshape(height, width, 4)
    bpy.data.images.remove(image)
    return numpy.round(data[::-1] * 255)


def _mesh_stats(name):
    """Bounding box, origin and the colormap colour of every face of one Roads model."""
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=str(ROADS_MODELS / f"{name}.glb"))
    objects = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    points = numpy.array([tuple(o.matrix_world @ v.co) for o in objects for v in o.data.vertices])
    colormap = _pixels(ROADS_MODELS / "Textures" / "colormap.png")
    size = colormap.shape[0]
    faces = []
    for obj in objects:
        mesh = obj.data
        uvs = mesh.uv_layers.active.data
        for polygon in mesh.polygons:
            u = sum(uvs[i].uv.x for i in polygon.loop_indices) / polygon.loop_total
            v = sum(uvs[i].uv.y for i in polygon.loop_indices) / polygon.loop_total
            x = min(size - 1, int(u * size))
            y = min(size - 1, int((1 - v) * size))
            colour = "#%02x%02x%02x" % tuple(int(c) for c in colormap[y, x, :3])
            normal = tuple(round(c, 3) for c in obj.matrix_world.to_3x3() @ polygon.normal)
            faces.append((colour, normal, polygon.area))
    return objects, points, faces


# Pixel windows (x0, y0, x1, y1, exclusive ends) inside each face of the 64 px Previews/tile-high.png, read off the
# image: the top face, the left side face and the right side face, away from their anti-aliased edges.
FACE_WINDOWS = {"top": (26, 20, 41, 29), "left": (20, 40, 27, 44), "right": (47, 37, 50, 41)}


def measure():
    """Prints the D204 values measured on the real City Kit (Roads) files (art/rig/measurements.md)."""
    print(f"blender {bpy.app.version_string}")
    print("== unit size and anchor (glTF models, Blender units, Z up)")
    for name in ("road-straight", "road-square", "road-crossroad", "road-bend", "tile-low", "tile-high"):
        objects, points, faces = _mesh_stats(name)
        low, high = points.min(axis=0), points.max(axis=0)
        origin = tuple(round(c, 4) for c in objects[0].location)
        print(f"{name}: objects {len(objects)} origin {origin} x {low[0]:.4f}..{high[0]:.4f} "
              f"y {low[1]:.4f}..{high[1]:.4f} z {low[2]:.4f}..{high[2]:.4f}")
    print("== orthographic scale and anchor derived from the unit size")
    print(f"tile units {rig.TILE_UNITS} diagonal {rig.TILE_UNITS * math.sqrt(2):.4f} -> ortho scale "
          f"{rig.ORTHO_SCALE:.4f} ({rig.CANVAS_PX / rig.ORTHO_SCALE:.3f} px per unit)")
    print(f"tile centre {rig.TILE_CENTRE_FROM_TOP_PX} px from top -> camera shift_y {rig.SHIFT_Y:.5f}")
    print("== face brightness (Previews/tile-high.png, mean of each face window)")
    preview = _pixels(ROADS / "Previews" / "tile-high.png")
    means = {}
    for face, (x0, y0, x1, y1) in FACE_WINDOWS.items():
        window = preview[y0:y1, x0:x1]
        assert (window[:, :, 3] == 255).all(), f"{face} window is not fully opaque"
        means[face] = window[:, :, :3].reshape(-1, 3).mean(axis=0)
    for face, rgb in means.items():
        ratio = rgb / means["top"]
        print(f"{face}: window {FACE_WINDOWS[face]} rgb ({rgb[0]:.1f}, {rgb[1]:.1f}, {rgb[2]:.1f}) "
              f"ratio to top r {ratio[0]:.3f} g {ratio[1]:.3f} "
              f"b {ratio[2]:.3f} mean {rgb.mean() / means['top'].mean():.3f}")
    _, _, faces = _mesh_stats("tile-high")
    print("tile-high texture colours by face normal: "
          + ", ".join(sorted({f"{normal} {colour}" for colour, normal, _ in faces})))
    print("== palette")
    colormap = _pixels(ROADS_MODELS / "Textures" / "colormap.png")
    colours, counts = numpy.unique(colormap.reshape(-1, 4).astype(int), axis=0, return_counts=True)
    print(f"colormap {colormap.shape[1]}x{colormap.shape[0]}, {len(colours)} colours; flat swatches "
          "(at least 64 x 64 px in total):")
    for colour, count in sorted(zip(colours.tolist(), counts.tolist()), key=lambda c: -c[1]):
        if count >= 4096:
            print("  #%02x%02x%02x alpha %d: %d px" % (*colour, count))
    for name in ("road-straight", "road-square", "tile-low"):
        _, _, faces = _mesh_stats(name)
        area = {}
        for colour, normal, face_area in faces:
            if normal[2] > 0.5:  # faces seen from above; the underside and the slab edges are left out
                area[colour] = area.get(colour, 0.0) + face_area
        print(f"{name} top-face colours by area: "
              + ", ".join(f"{c} {a:.3f}" for c, a in sorted(area.items(), key=lambda i: -i[1])))


JOBS = {"pilot-tile": pilot_tile, "measure": measure}


def main(argv):
    if len(argv) != 1 or argv[0] not in JOBS:
        print(f"usage: blender --background --python art/tools/render.py -- <{'|'.join(JOBS)}>", file=sys.stderr)
        sys.exit(2)
    JOBS[argv[0]]()


main(sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else [])
