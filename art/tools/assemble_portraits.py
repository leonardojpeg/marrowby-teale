"""Assemble dialogue portraits from Kenney Modular Characters parts and drawn props (D207, design 8.7).

Usage, from the repository root (Python 3 with the packages in art/tools/requirements.txt):

    python art/tools/assemble_portraits.py ruth            # every expression in art/portraits/ruth.json
    python art/tools/assemble_portraits.py ruth neutral    # only the named expressions

A recipe (art/portraits/<character>.json) lists layers from back to front:

    {"id": "torso", "part": "<source id>:<path inside the pack ZIP>", "center": [x, y], "flip": false, "rotate": 0}
    {"prop": "<name>", "at": [x, y], "scale": 1.0, "rotate": 0, "clipTo": "<id of an earlier part layer>"}
    {"slot": "<name>"}   replaced by the layers the expression lists under "slots" -> "<name>"
Each expression names its "output" path, or a list of paths that all receive the same image.

Parts are read from art/parts/<source id>/<path>, the committed copies of the files taken from the pack.
Props are vector shape files in art/portraits/props/<name>.json, drawn at 4x and reduced, flat fills only.
Each written PNG is recorded in art/outputs.json with its source ids and SHA-256.
"""

import hashlib
import json
import sys
from pathlib import Path

import PIL
from PIL import Image, ImageChops, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
ART = ROOT / "art"
SUPERSAMPLE = 4


def colour(value):
    value = value.lstrip("#")
    rgb = tuple(int(value[i:i + 2], 16) for i in (0, 2, 4))
    alpha = int(value[6:8], 16) if len(value) == 8 else 255
    return rgb + (alpha,)


def load_part(ref):
    source_id, path = ref.split(":", 1)
    file = ART / "parts" / source_id / path
    return source_id, Image.open(file).convert("RGBA")


def transform(image, flip=False, rotate=0.0, scale=1.0):
    if flip:
        image = image.transpose(Image.Transpose.FLIP_LEFT_RIGHT)
    if scale != 1.0:
        size = (round(image.width * scale), round(image.height * scale))
        image = image.resize(size, Image.Resampling.LANCZOS)
    if rotate:
        image = image.rotate(rotate, resample=Image.Resampling.BICUBIC, expand=True)
    return image


def render_prop(prop):
    """Draws a prop's shapes on a transparent layer at SUPERSAMPLE x, then reduces it to 1x."""
    width, height = prop["size"]
    s = SUPERSAMPLE
    layer = Image.new("RGBA", (width * s, height * s), (0, 0, 0, 0))
    for shape in prop["shapes"]:
        # Each shape is drawn on its own mask, so "erase" can cut through the shapes drawn before it.
        mask = Image.new("L", layer.size, 0)
        draw = ImageDraw.Draw(mask)
        kind = shape["type"]
        if kind == "ellipse":
            draw.ellipse([v * s for v in shape["box"]], fill=255)
        elif kind == "rect":
            draw.rounded_rectangle([v * s for v in shape["box"]], radius=shape.get("radius", 0) * s, fill=255)
        elif kind == "polygon":
            draw.polygon([(x * s, y * s) for x, y in shape["points"]], fill=255)
        elif kind == "chord":
            draw.chord([v * s for v in shape["box"]], shape["start"], shape["end"], fill=255)
        elif kind == "line":
            points = [(x * s, y * s) for x, y in shape["points"]]
            w = shape["width"] * s
            draw.line(points, fill=255, width=round(w))
            for x, y in points:  # round caps and joints
                draw.ellipse([x - w / 2, y - w / 2, x + w / 2, y + w / 2], fill=255)
        else:
            raise ValueError(f"unknown shape type {kind!r} in prop {prop['name']!r}")
        if shape.get("erase"):
            alpha = ImageChops.subtract(layer.getchannel("A"), mask)
            layer.putalpha(alpha)
        else:
            fill = colour(shape["fill"])
            paint = Image.new("RGBA", layer.size, fill)
            paint.putalpha(ImageChops.multiply(mask, Image.new("L", layer.size, fill[3])))
            layer = Image.alpha_composite(layer, paint)
    return layer.resize((width, height), Image.Resampling.LANCZOS)


def place(canvas, image, top_left):
    layer = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    layer.paste(image, top_left)
    return layer


def assemble(recipe, expression_name):
    expression = recipe["expressions"][expression_name]
    canvas = Image.new("RGBA", tuple(recipe["canvas"]), (0, 0, 0, 0))
    masks = {}
    sources = []

    layers = []
    for layer in recipe["layers"]:
        if "slot" in layer:
            layers.extend(expression["slots"].get(layer["slot"], []))
        else:
            layers.append(layer)

    for layer in layers:
        if "part" in layer:
            source_id, image = load_part(layer["part"])
            image = transform(image, layer.get("flip", False), layer.get("rotate", 0), layer.get("scale", 1.0))
            cx, cy = layer["center"]
            placed = place(canvas, image, (round(cx - image.width / 2), round(cy - image.height / 2)))
        elif "prop" in layer:
            prop = json.loads((ART / "portraits" / "props" / f"{layer['prop']}.json").read_text(encoding="utf-8"))
            source_id = prop["sourceId"]
            image = render_prop(prop)
            ox, oy = prop["origin"]
            scale = layer.get("scale", 1.0)
            # Transform about the prop's origin so "at" stays where the origin lands.
            pad = Image.new("RGBA", (image.width * 2, image.height * 2), (0, 0, 0, 0))
            pad.paste(image, (image.width - ox, image.height - oy))
            pad = transform(pad, layer.get("flip", False), layer.get("rotate", 0), scale)
            ax, ay = layer["at"]
            placed = place(canvas, pad, (round(ax - pad.width / 2), round(ay - pad.height / 2)))
        else:
            raise ValueError(f"layer without part, prop or slot: {layer}")
        if "clipTo" in layer:
            placed.putalpha(ImageChops.multiply(placed.getchannel("A"), masks[layer["clipTo"]]))
        if "id" in layer:
            masks[layer["id"]] = placed.getchannel("A")
        canvas = Image.alpha_composite(canvas, placed)
        if source_id not in sources:
            sources.append(source_id)
    return canvas, sources


def record_output(path, sources, recipe_ref):
    outputs_file = ART / "outputs.json"
    outputs = json.loads(outputs_file.read_text(encoding="utf-8")) if outputs_file.exists() else {"outputs": {}}
    sha256 = hashlib.sha256((ROOT / path).read_bytes()).hexdigest()
    outputs["outputs"][path] = {
        "sources": sources,
        "recipe": recipe_ref,
        "tool": "art/tools/assemble_portraits.py",
        "python": sys.version.split()[0],
        "pillow": PIL.__version__,
        "sha256": sha256,
    }
    outputs["outputs"] = dict(sorted(outputs["outputs"].items()))
    outputs_file.write_text(json.dumps(outputs, indent=2) + "\n", encoding="utf-8", newline="\n")
    return sha256


def main(argv):
    if not argv:
        print(__doc__)
        return 2
    character, wanted = argv[0], argv[1:]
    recipe_path = ART / "portraits" / f"{character}.json"
    recipe = json.loads(recipe_path.read_text(encoding="utf-8"))
    for name in wanted or list(recipe["expressions"]):
        image, sources = assemble(recipe, name)
        outputs = recipe["expressions"][name]["output"]
        for output in [outputs] if isinstance(outputs, str) else outputs:
            target = ROOT / output
            target.parent.mkdir(parents=True, exist_ok=True)
            image.save(target, optimize=True)
            sha256 = record_output(output, sources, f"art/portraits/{character}.json#{name}")
            print(f"{output} {image.width}x{image.height} {target.stat().st_size} bytes sha256 {sha256}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
