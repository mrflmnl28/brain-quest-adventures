#!/usr/bin/env python3
"""
Higher-detail ground/water/road tiles for Brain Quest Adventures.

The game packs every tile ID from src/tilepics into the atlas, so replacing
pixels here is safe: ids, names and collision flags never change.

What it does
------------
* grass      : derives a fine mottled texture from the existing 1grasss tile
               and replaces only edge-connected flat grass background pixels.
               Trees, houses, bushes etc. keep their art but lose the flat
               green halo because their baked background gets the same texture.
* water*     : regenerates water variants with depth mottling and wave crests.
* lily*      : removes the baked blue background so the new water shows through.
* road*      : remaps the old cobble palette to a warmer, cleaner ramp and adds
               sparse highlights/cracks, preserving every edge shape.

Usage
-----
    python tools/hd_tiles.py --root . --stage src/tilepics_hd
    python tools/hd_tiles.py --root . --apply      # backs up, then overwrites

The script is intentionally deterministic so repeated previews look identical.
"""
from __future__ import annotations

import argparse
import hashlib
import math
import shutil
import sys
import zipfile
from pathlib import Path

from PIL import Image

BASE_GRASS = (112, 153, 50, 255)
TEXTURE_SOURCE = "1grasss"


def load_rgba(path: Path) -> Image.Image:
    return Image.open(path).convert("RGBA")


def color_distance(a, b) -> int:
    return abs(a[0] - b[0]) + abs(a[1] - b[1]) + abs(a[2] - b[2]) + abs(a[3] - b[3])


def background_mask(image: Image.Image, color, tolerance: int = 0) -> bytearray:
    """Edge-connected pixels equal (or very close) to `color`."""
    width, height = image.size
    pixels = image.load()
    mask = bytearray(width * height)
    stack: list[tuple[int, int]] = []

    def matches(x: int, y: int) -> bool:
        c = pixels[x, y]
        return c[3] > 0 and color_distance(c, color) <= tolerance

    for x in range(width):
        if matches(x, 0):
            stack.append((x, 0))
        if matches(x, height - 1):
            stack.append((x, height - 1))
    for y in range(height):
        if matches(0, y):
            stack.append((0, y))
        if matches(width - 1, y):
            stack.append((width - 1, y))

    while stack:
        x, y = stack.pop()
        index = y * width + x
        if mask[index]:
            continue
        if not matches(x, y):
            continue
        mask[index] = 1
        if x > 0:
            stack.append((x - 1, y))
        if x + 1 < width:
            stack.append((x + 1, y))
        if y > 0:
            stack.append((x, y - 1))
        if y + 1 < height:
            stack.append((x, y + 1))
    return mask


def grass_texture(source: Image.Image) -> Image.Image:
    """Recolour the proven 1grasss texture to the flat map-0 grass palette."""
    mapping = {
        (112, 171, 70, 255): (112, 153, 50, 255),
        (145, 184, 60, 255): (128, 168, 60, 255),
        (95, 153, 76, 255): (94, 138, 50, 255),
        (174, 198, 54, 255): (150, 182, 64, 255),
        (110, 175, 110, 255): (104, 160, 96, 255),
        (174, 169, 91, 255): (170, 178, 104, 255),
        (145, 195, 129, 255): (138, 184, 122, 255),
        (185, 183, 119, 255): (178, 188, 124, 255),
    }
    out = source.copy()
    pixels = out.load()
    width, height = out.size
    for y in range(height):
        for x in range(width):
            pixel = pixels[x, y]
            pixels[x, y] = mapping.get(pixel, pixel)
    return out


def texture_ground(image: Image.Image, texture: Image.Image) -> Image.Image:
    mask = background_mask(image, BASE_GRASS)
    if not any(mask):
        return image
    out = image.copy()
    pixels = out.load()
    tex = texture.load()
    width, height = out.size
    texture_width, texture_height = texture.size
    for index, flag in enumerate(mask):
        if flag:
            x = index % width
            y = index // width
            pixels[x, y] = tex[x % texture_width, y % texture_height]
    return out


def water_tile(variant: int, size: int = 48) -> Image.Image:
    """Seamless water with soft depth mottling and broken wave crests."""
    base = (99, 155, 255)
    shallow = (114, 171, 255)
    deep = (86, 143, 246)
    crest = (146, 214, 255)
    dim = (120, 185, 250)
    foam = (208, 244, 255)
    rng_seed = 700 + variant
    phases = [
        (rng_seed * 1.7) % math.tau,
        (rng_seed * 2.3) % math.tau,
        (rng_seed * 3.1) % math.tau,
        (rng_seed * 0.7) % math.tau,
    ]
    image = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    pixels = image.load()

    for y in range(size):
        for x in range(size):
            n = (
                0.60 * math.sin(math.tau * x / 16 + phases[0]) * math.cos(math.tau * y / 24 + phases[1])
                + 0.40 * math.sin(math.tau * x / 8 + phases[2]) * math.cos(math.tau * y / 12 + phases[3])
            )
            if n < -0.62:
                color = deep
            elif n > 0.62:
                color = shallow
            else:
                color = base
            pixels[x, y] = (*color, 255)

    # Two broken crest lines per tile. Horizontal periods divide 48, so the
    # pattern wraps cleanly onto the next copy of the same variant.
    for wave in range(2):
        baseline = (12 + variant * 7 + wave * 19) % size
        amplitude = 1.6 + wave * 0.8
        phase = phases[wave] + variant * 0.9
        for x in range(size):
            y = int(round(baseline + amplitude * math.sin(math.tau * x / 48 + phase))) % size
            roll = (x + variant * 4 + wave * 5) % 11
            if roll < 5:
                pixels[x, y] = (*(crest if wave == 0 else dim), 255)
            if roll == 7:
                pixels[(x + 1) % size, (y + 1) % size] = (*foam, 255)

    for sparkle in range(3):
        x = (variant * 13 + sparkle * 17) % size
        y = (variant * 7 + sparkle * 11) % size
        pixels[x, y] = (*foam, 255)

    return image


def lily_tile(image: Image.Image) -> Image.Image:
    """Put the lily pads on the new water instead of the old flat blue."""
    out = water_tile(2)
    source = image.load()
    pixels = out.load()
    width, height = out.size
    for y in range(height):
        for x in range(width):
            r, g, b, a = source[x, y]
            if not (a > 0 and b > 150 and b > r + 35 and b > g + 20):
                pixels[x, y] = (r, g, b, a)
    return out


# Muted cobble ramp. The old one was almost orange and made the road the
# brightest thing on screen, which fought with the grass and water.
# Both the pre-HD ramp and the muted ramp map onto the muted ramp, so the
# script is idempotent: running it twice does not darken the road again.
ROAD_RAMP = {
    (228, 205, 158, 255): (206, 190, 158, 255),
    (211, 183, 124, 255): (184, 164, 126, 255),
    (172, 128, 76, 255): (166, 139, 104, 255),
    (132, 92, 60, 255): (146, 120, 92, 255),
    (105, 72, 50, 255): (128, 103, 80, 255),
    (90, 61, 44, 255): (112, 90, 70, 255),
    (206, 190, 158, 255): (206, 190, 158, 255),
    (184, 164, 126, 255): (184, 164, 126, 255),
    (166, 139, 104, 255): (166, 139, 104, 255),
    (146, 120, 92, 255): (146, 120, 92, 255),
    (128, 103, 80, 255): (128, 103, 80, 255),
    (112, 90, 70, 255): (112, 90, 70, 255),
}


def road_tile(image: Image.Image, name: str) -> Image.Image:
    out = image.copy()
    pixels = out.load()
    width, height = out.size

    for y in range(height):
        for x in range(width):
            pixel = pixels[x, y]
            if pixel[3] == 0:
                continue
            mapped = ROAD_RAMP.get(pixel)
            if mapped is not None:
                pixels[x, y] = mapped
                continue

            # Unseen browns (restored backup, hand-edited tile): fall back to
            # the ramp bands so the result still matches the rest of the road.
            r, g, b, a = pixel
            if not (r > g > b and r - b >= 25 and r > 80):
                continue
            if r >= 180 and g >= 140:
                pixels[x, y] = (206, 190, 158, 255)
            elif r >= 150 and g >= 100:
                pixels[x, y] = (166, 139, 104, 255)
            elif r >= 130:
                pixels[x, y] = (146, 120, 92, 255)
            else:
                pixels[x, y] = (128, 103, 80, 255)
    return out


def file_digest(path: Path) -> str:
    return hashlib.md5(path.read_bytes()).hexdigest()


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", default=".", help="repository root")
    parser.add_argument("--stage", default="src/tilepics_hd", help="staging directory")
    parser.add_argument("--apply", action="store_true", help="backup and overwrite src/tilepics")
    args = parser.parse_args()

    root = Path(args.root).resolve()
    source = root / "src" / "tilepics"
    stage = (root / args.stage).resolve() if not Path(args.stage).is_absolute() else Path(args.stage)

    if not source.is_dir():
        print(f"missing {source}", file=sys.stderr)
        return 2

    texture_source = load_rgba(source / f"{TEXTURE_SOURCE}.png")
    texture = grass_texture(texture_source)

    stage.mkdir(parents=True, exist_ok=True)
    changed = 0
    processed = 0
    ground_tiles = 0
    road_tiles = 0
    water_tiles = 0

    for path in sorted(source.glob("*.png")):
        name = path.stem
        image = load_rgba(path)
        original = image

        if name.startswith("water"):
            variant = int(name[5]) if name[5].isdigit() else 1
            if "_" in name:
                variant += 4
            image = water_tile(variant)
            water_tiles += 1
        elif name.startswith("lily"):
            image = lily_tile(image)
        elif name.startswith("road"):
            image = texture_ground(road_tile(image, name), texture)
            road_tiles += 1
        else:
            # Ground pass also covers trees/houses/bushes whose baked
            # background is the flat grass colour.
            if name != TEXTURE_SOURCE:
                image = texture_ground(image, texture)
                ground_tiles += 1

        processed += 1
        if image.tobytes() != original.tobytes():
            image.save(stage / path.name)
            changed += 1

    print(f"processed {processed} tiles")
    print(f"  ground/objects {ground_tiles}, water {water_tiles}, road {road_tiles}")
    print(f"  changed {changed} -> {stage}")

    if args.apply:
        backup_dir = root / "backup"
        backup_dir.mkdir(exist_ok=True)
        archive = backup_dir / "tilepics-before-hd.zip"
        if not archive.exists():
            print(f"backing up {source} -> {archive}")
            with zipfile.ZipFile(archive, "w", zipfile.ZIP_DEFLATED) as zf:
                for path in sorted(source.glob("*.png")):
                    zf.write(path, path.name)
        for path in sorted(stage.glob("*.png")):
            shutil.copy2(path, source / path.name)
        print(f"applied {len(list(stage.glob('*.png')))} files to {source}")
        print("run tools/build.ps1 to repack the atlas")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
