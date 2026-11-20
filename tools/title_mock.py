"""Render title-screen candidates straight from the real tile atlas.

Dev-only helper: no game code depends on this file.

Usage:
    python tools/title_mock.py overview 0 0.25
    python tools/title_mock.py crop 0 480 1248 tools/title_crop.png
    python tools/title_mock.py crop 0 480 1248 tools/title_crop.png --sprites
"""
from __future__ import annotations

import os
import sys
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TILE = 48
VIEW_W, VIEW_H = 960, 768


def load_atlas() -> dict[int, Image.Image]:
    atlas: dict[int, Image.Image] = {}
    pages: dict[int, Image.Image] = {}
    with open(os.path.join(ROOT, "src", "tiles", "atlas", "tiles-atlas.txt"), "r", encoding="utf-8") as fh:
        lines = [ln.rstrip("\n") for ln in fh]
    i = 0
    count = 0
    while i < len(lines):
        parts = lines[i].split("\t")
        if parts[0] == "page":
            pages[int(parts[1])] = Image.open(
                os.path.join(ROOT, "src", "tiles", "atlas", parts[2])
            ).convert("RGBA")
        elif parts[0] == "tiles":
            count = int(parts[1])
            i += 1
            break
        i += 1

    for _ in range(count):
        t = lines[i].split("\t")
        i += 1
        tid = int(t[0])
        page = int(t[1])
        x, y, w, h = int(t[2]), int(t[3]), int(t[4]), int(t[5])
        atlas[tid] = pages[page].crop((x, y, x + w, y + h))
    return atlas


def load_map(map_id: int) -> list[list[int]]:
    names = {
        0: "map01_1.txt", 1: "interior01.txt", 2: "way.txt", 3: "BHinterior.txt",
        4: "merchantinterior.txt", 5: "characterTent.txt", 6: "forest.txt",
        7: "maps_winter.txt", 8: "cave.txt", 9: "cliff.txt", 10: "desert_maps.txt",
        11: "forestInterior.txt", 12: "winter_interior.txt",
        13: "winter_boss_interior.txt", 14: "CIBoss.txt", 15: "CINTcliff.txt",
        16: "caveint.txt", 17: "desert_boss_interior.txt", 18: "BforestInt.txt",
        19: "desert_interior.txt",
    }
    path = os.path.join(ROOT, "src", "maps", names[map_id])
    rows = []
    with open(path, "r", encoding="utf-8") as fh:
        for line in fh:
            if line.strip():
                rows.append([int(v) for v in line.split()])
    return rows


def render_crop(atlas, tiles, cam_x, cam_y, w=VIEW_W, h=VIEW_H) -> Image.Image:
    out = Image.new("RGBA", (w, h), (0, 0, 0, 255))
    start_col = cam_x // TILE
    start_row = cam_y // TILE
    cols = w // TILE + 2
    rows = h // TILE + 2
    for r in range(rows):
        row = start_row + r
        if row < 0 or row >= len(tiles):
            continue
        for c in range(cols):
            col = start_col + c
            if col < 0 or col >= len(tiles[row]):
                continue
            img = atlas.get(tiles[row][col])
            if img is None:
                continue
            if img.size != (TILE, TILE):
                img = img.resize((TILE, TILE), Image.NEAREST)
            out.alpha_composite(img, (col * TILE - cam_x, row * TILE - cam_y))
    return out


def overlay_sprites(img: Image.Image) -> Image.Image:
    def load(rel: str, size: int | None = None):
        im = Image.open(os.path.join(ROOT, "src", rel)).convert("RGBA")
        if size:
            im = im.resize((size, size), Image.NEAREST)
        return im

    player = load("playerpic/FRONT/FIGHTER FRONT1.png", TILE)
    npc = load("npc/femalechildNPC.png", TILE)
    slime = load("monsterpics/greenslime_down_1.png", TILE)
    orc = load("monsterpics/OrcShield FRONT1.png", TILE)

    img.alpha_composite(player, (456, 336))
    img.alpha_composite(npc, (664, 288))
    img.alpha_composite(slime, (376, 384))
    img.alpha_composite(orc, (760, 320))
    return img


def main() -> None:
    if len(sys.argv) < 3:
        print(__doc__)
        return
    mode = sys.argv[1]
    map_id = int(sys.argv[2])
    atlas = load_atlas()
    tiles = load_map(map_id)

    if mode == "overview":
        scale = float(sys.argv[3]) if len(sys.argv) > 3 else 0.25
        w = int(len(tiles[0]) * TILE * scale)
        h = int(len(tiles) * TILE * scale)
        full = render_crop(atlas, tiles, 0, 0, len(tiles[0]) * TILE, len(tiles) * TILE)
        full = full.convert("RGB").resize((w, h), Image.NEAREST)
        out = os.path.join(ROOT, "tools", f"title_overview_{map_id}.png")
        full.save(out)
        print(out, full.size)
        return

    if mode == "crop":
        cam_x, cam_y = int(sys.argv[3]), int(sys.argv[4])
        out = sys.argv[5] if len(sys.argv) > 5 else os.path.join(ROOT, "tools", "title_crop.png")
        scale = 1.0
        if "--scale" in sys.argv:
            scale = float(sys.argv[sys.argv.index("--scale") + 1])
        w = int(VIEW_W / scale)
        h = int(VIEW_H / scale)
        img = render_crop(atlas, tiles, cam_x, cam_y, w, h)
        if "--sprites" in sys.argv:
            img = overlay_sprites(img)
        if scale != 1.0:
            img = img.resize((VIEW_W, VIEW_H), Image.NEAREST)
        img.convert("RGB").save(out)
        print(out, img.size)
        return


if __name__ == "__main__":
    main()
