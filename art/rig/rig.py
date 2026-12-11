"""The one render rig of Marrowby & Teale (design 8.7 "Rendering", D204, D29).

Every render of a Kenney 3D model or a custom prop goes through build_scene(), so all sprites share one camera,
one canvas, one anchor and one face shading, and their layers stack pixel-exactly (D199). The values below were
measured on the real City Kit (Roads) files before the first render; art/rig/measurements.md records how.
"""
import math
import struct
import tempfile
import zlib
from pathlib import Path

import bpy
import numpy
from mathutils import Euler, Vector

# D204: orthographic camera at X 60, Y 0, Z 45 degrees; looking down 30 degrees gives the 2:1 tile (sin 30 = 0.5).
CAMERA_ROTATION_DEG = (60.0, 0.0, 45.0)
CANVAS_PX = 512
TILE_PX = (128, 64)
# Measured: a City Kit (Roads) tile is 1 x 1 Blender units, centred on its origin, its ground face at z = 0.
TILE_UNITS = 1.0
# The tile's diagonal (sqrt 2 units) spans 128 px of the 512 px canvas: 512 / (128 / sqrt 2) = 4 sqrt 2.
ORTHO_SCALE = CANVAS_PX / (TILE_PX[0] / (TILE_UNITS * math.sqrt(2)))
# Kenney's Tiled offset (X -192, Y 170) puts the tile centre 310 px from the canvas top, 54 px below its middle.
TILE_CENTRE_FROM_TOP_PX = 310
SHIFT_Y = (TILE_CENTRE_FROM_TOP_PX - CANVAS_PX / 2) / CANVAS_PX
CAMERA_DISTANCE = 20.0
# Measured face brightness in sRGB, mean of R, G and B relative to the top face (Previews/tile-high.png: 0.802 and
# 0.697); the light comes from the front-left.
FACE_BRIGHTNESS = {"top": 1.00, "left": 0.80, "right": 0.70}
SAMPLES = 64
SEED = 0


def _linear(ratio):
    """Emission scales linear light; Standard view encodes it with about a 2.2 gamma, so an sRGB ratio r is r^2.2."""
    return ratio ** 2.2


def build_scene():
    """Empties the file and sets up the camera, canvas, colour management and engine of the rig."""
    bpy.ops.wm.read_factory_settings(use_empty=True)
    scene = bpy.context.scene
    scene.world = None
    render = scene.render
    render.engine = "CYCLES"
    render.resolution_x = CANVAS_PX
    render.resolution_y = CANVAS_PX
    render.resolution_percentage = 100
    render.film_transparent = True
    render.use_freestyle = False  # D204: no outlines
    render.image_settings.file_format = "PNG"
    render.image_settings.color_mode = "RGBA"
    render.image_settings.color_depth = "8"
    scene.cycles.device = "CPU"
    scene.cycles.samples = SAMPLES
    scene.cycles.seed = SEED
    scene.cycles.use_denoising = False
    scene.cycles.max_bounces = 0
    scene.view_settings.view_transform = "Standard"  # D204: palette colours come through unchanged
    scene.view_settings.look = "None"
    scene.view_settings.exposure = 0.0
    scene.view_settings.gamma = 1.0

    camera_data = bpy.data.cameras.new("rig-camera")
    camera_data.type = "ORTHO"
    camera_data.ortho_scale = ORTHO_SCALE
    camera_data.shift_y = SHIFT_Y
    camera_data.clip_start = 0.1
    camera_data.clip_end = CAMERA_DISTANCE * 2
    camera = bpy.data.objects.new("rig-camera", camera_data)
    rotation = Euler([math.radians(a) for a in CAMERA_ROTATION_DEG], "XYZ")
    camera.rotation_euler = rotation
    view = rotation.to_matrix() @ Vector((0.0, 0.0, -1.0))
    camera.location = -view * CAMERA_DISTANCE  # the world origin is the tile-centre anchor
    scene.collection.objects.link(camera)
    scene.camera = camera
    return scene


def import_model(path):
    """Imports one glTF model at the anchor and gives every material the rig's flat shading."""
    bpy.ops.import_scene.gltf(filepath=str(path))
    for material in {slot.material for obj in bpy.context.scene.objects if obj.type == "MESH"
                     for slot in obj.material_slots if slot.material}:
        _flat_shade(material)


def _flat_shade(material):
    """Texture colour times a fixed brightness per face direction, emitted with no lights, shadows or gradients.

    The camera looks from +X/-Y, so faces along world Y show on the left and faces along world X on the right.
    The weights use the squared components of the true (unsmoothed) normal, which sum to 1, so every face is flat.
    """
    tree = material.node_tree
    texture = next(n for n in tree.nodes if n.type == "TEX_IMAGE")
    texture.interpolation = "Closest"  # each face keeps its exact colormap swatch
    # Keep the texture and its whole coordinate chain (the glTF importer adds a UV Map and a Mapping node).
    keep, pending = set(), [texture]
    while pending:
        node = pending.pop()
        keep.add(node.name)
        pending += [link.from_node for link in tree.links if link.to_node == node]
    for node in [n for n in tree.nodes if n.name not in keep]:
        tree.nodes.remove(node)
    geometry = tree.nodes.new("ShaderNodeNewGeometry")
    split = tree.nodes.new("ShaderNodeSeparateXYZ")
    tree.links.new(geometry.outputs["True Normal"], split.inputs["Vector"])
    total = None
    for axis, face in (("X", "right"), ("Y", "left"), ("Z", "top")):
        square = tree.nodes.new("ShaderNodeMath")
        square.operation = "MULTIPLY"
        tree.links.new(split.outputs[axis], square.inputs[0])
        tree.links.new(split.outputs[axis], square.inputs[1])
        weighted = tree.nodes.new("ShaderNodeMath")
        weighted.operation = "MULTIPLY"
        tree.links.new(square.outputs[0], weighted.inputs[0])
        weighted.inputs[1].default_value = _linear(FACE_BRIGHTNESS[face])
        if total is None:
            total = weighted
        else:
            add = tree.nodes.new("ShaderNodeMath")
            add.operation = "ADD"
            tree.links.new(total.outputs[0], add.inputs[0])
            tree.links.new(weighted.outputs[0], add.inputs[1])
            total = add
    emission = tree.nodes.new("ShaderNodeEmission")
    tree.links.new(texture.outputs["Color"], emission.inputs["Color"])
    tree.links.new(total.outputs[0], emission.inputs["Strength"])
    output = tree.nodes.new("ShaderNodeOutputMaterial")
    tree.links.new(emission.outputs["Emission"], output.inputs["Surface"])


def render_to(path):
    """Renders the current scene to a PNG at path, byte-identical on every re-render of the same rig and model.

    Cycles writes its render times into the PNG's text chunks, so the render goes to a temporary file and its
    pixels are written again here without any metadata.
    """
    path.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory() as folder:
        rendered = Path(folder) / "render.png"
        bpy.context.scene.render.filepath = str(rendered)
        bpy.ops.render.render(write_still=True)
        image = bpy.data.images.load(str(rendered))
        width, height = image.size
        pixels = numpy.array(image.pixels[:], dtype=numpy.float64).reshape(height, width, 4)
        bpy.data.images.remove(image)
    rows = numpy.round(pixels[::-1] * 255).astype(numpy.uint8)  # Blender's rows run bottom-up
    raw = b"".join(b"\x00" + row.tobytes() for row in rows)

    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    path.write_bytes(b"\x89PNG\r\n\x1a\n"
                     + chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
                     + chunk(b"sRGB", b"\x00")
                     + chunk(b"IDAT", zlib.compress(raw, 9))
                     + chunk(b"IEND", b""))
