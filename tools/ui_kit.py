#!/usr/bin/env python3
"""Build the 16px UI kit used by src/ui/*.

Source art: Kenney "UI Pack - Pixel Adventure" (CC0).
The pack's small 16x16 tiles are recoloured with the game's per-biome ramps.
All output is 16x16 so the Java 9-slice renderer can scale it by 3 (48px).

Usage:
    python tools/ui_kit.py --root D:\\My2dGame
"""
from __future__ import annotations

import argparse
import os
import shutil
from dataclasses import dataclass
from pathlib import Path

from PIL import Image, ImageDraw

PACK = Path("art/source/kenney-ui-pack-pixel-adventure")
TILES = PACK / "Tiles/Small tiles/Thick outline"


@dataclass(frozen=True)
class Theme:
    key: str
    edge: str
    fill: str
    edge_light: str
    accent: str
    accent_light: str
    text: str


THEMES = [
    Theme("town",   "#3a2718", "#4e3724", "#9a6c3c", "#e0aa4e", "#f6d58a", "#fbefd9"),
    Theme("timber", "#2f1d10", "#4a2f1a", "#8a5a2e", "#d99a45", "#f0c078", "#f8e9cf"),
    Theme("forest", "#1d2a14", "#2f4220", "#6f8c42", "#b6d06a", "#e0f0a0", "#f0f6dc"),
    Theme("winter", "#223142", "#365066", "#8fb4d0", "#d6ecff", "#ffffff", "#f4fbff"),
    Theme("cave",   "#1a1411", "#2c2420", "#6b513c", "#e0893f", "#ffc070", "#f3e4d0"),
    Theme("cliff",  "#2a2118", "#473724", "#9a7a4a", "#d8b05e", "#f4d894", "#f7edd8"),
    Theme("desert", "#3a2614", "#5c4024", "#b98a4c", "#f0c468", "#ffe0a0", "#fff4dc"),
    Theme("void",   "#24111d", "#3a1c2b", "#8a3a4a", "#e05a6a", "#ff9aa6", "#ffe9ee"),
]


def rgb(value: str) -> tuple[int, int, int, int]:
    value = value.lstrip("#")
    return (int(value[0:2], 16), int(value[2:4], 16), int(value[4:6], 16), 255)


def mix(a: str, b: str, t: float) -> str:
    ca, cb = rgb(a), rgb(b)
    out = tuple(round(ca[i] + (cb[i] - ca[i]) * t) for i in range(3))
    return "#%02x%02x%02x" % out


def recolor(src: Image.Image, mapping: dict[tuple[int, int, int, int], str]) -> Image.Image:
    out = Image.new("RGBA", src.size, (0, 0, 0, 0))
    pixels = src.load()
    dst = out.load()
    for y in range(src.height):
        for x in range(src.width):
            p = pixels[x, y]
            if p[3] == 0:
                continue
            dst[x, y] = rgb(mapping.get(p, mapping.get((p[0], p[1], p[2], 255), "#ff00ff")))
    return out


def recolor_by_luma(src: Image.Image, colors: list[str]) -> Image.Image:
    """Map the four opaque tones of a Kenney tile to a four-colour ramp."""
    tones = sorted(
        {p for p in src.getdata() if p[3] > 0},
        key=lambda p: 0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2],
    )
    ramp = [rgb(c) for c in colors]
    if len(tones) == len(ramp):
        mapping = dict(zip(tones, ramp))
    else:
        mapping = {}
        for p in tones:
            luma = 0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]
            idx = min(len(ramp) - 1, round(luma / 255 * (len(ramp) - 1)))
            mapping[p] = ramp[idx]
    out = Image.new("RGBA", src.size, (0, 0, 0, 0))
    src_px, dst_px = src.load(), out.load()
    for y in range(src.height):
        for x in range(src.width):
            p = src_px[x, y]
            if p[3] == 0:
                continue
            dst_px[x, y] = mapping[p]
    return out


def fill_outline(draw: ImageDraw.ImageDraw, shape, fill: str, outline: str = "#1a1010", width: int = 1):
    draw.shape(shape, fill=fill, outline=outline, width=width)


def icon_base() -> tuple[Image.Image, ImageDraw.ImageDraw]:
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    return im, ImageDraw.Draw(im)


def make_icons(out_dir: Path) -> None:
    out_dir.mkdir(parents=True, exist_ok=True)
    ink = "#1a1010"

    # ---- heart
    im, d = icon_base()
    d.ellipse((2, 2, 9, 9), fill="#d84a4a", outline=ink)
    d.ellipse((6, 2, 13, 9), fill="#d84a4a", outline=ink)
    d.polygon([(2, 6), (14, 6), (8, 14)], fill="#d84a4a", outline=ink)
    d.line([(4, 4), (5, 4)], fill="#ff9a8a")
    d.line([(8, 4), (9, 4)], fill="#ff9a8a")
    im.save(out_dir / "heart.png")

    # ---- coin
    im, d = icon_base()
    d.ellipse((2, 2, 13, 13), fill="#e8b340", outline=ink)
    d.ellipse((4, 4, 11, 11), outline="#a8701c")
    d.line([(6, 5), (9, 5)], fill="#ffe08a")
    d.line([(5, 6), (6, 6)], fill="#ffe08a")
    d.line([(8, 9), (9, 10)], fill="#a8701c")
    im.save(out_dir / "coin.png")

    # ---- key
    im, d = icon_base()
    d.ellipse((1, 4, 8, 11), outline="#f0c060", width=2)
    d.rectangle((8, 7, 14, 8), fill="#f0c060", outline=ink)
    d.rectangle((11, 8, 12, 11), fill="#f0c060", outline=ink)
    d.rectangle((13, 8, 14, 10), fill="#f0c060", outline=ink)
    im.save(out_dir / "key.png")

    # ---- clock
    im, d = icon_base()
    d.ellipse((2, 2, 13, 13), fill="#f4e6c8", outline=ink)
    d.ellipse((4, 4, 11, 11), outline="#b08a58")
    d.line([(8, 5), (8, 8), (10, 9)], fill=ink)
    d.line([(7, 1), (9, 1)], fill="#b08a58")
    im.save(out_dir / "clock.png")

    # ---- leaf
    im, d = icon_base()
    d.polygon([(3, 13), (4, 5), (13, 2), (12, 10)], fill="#7fb24a", outline=ink)
    d.line([(5, 12), (11, 4)], fill="#3d6a22")
    im.save(out_dir / "leaf.png")

    # ---- snowflake
    im, d = icon_base()
    for a, b in [((8, 2), (8, 13)), ((2, 8), (13, 8)), ((3, 3), (12, 12)), ((12, 3), (3, 12))]:
        d.line([a, b], fill="#d8ecff")
    for cx, cy in [(8, 2), (8, 13), (2, 8), (13, 8)]:
        d.point((cx, cy), fill="#ffffff")
    im.save(out_dir / "snow.png")

    # ---- flame
    im, d = icon_base()
    d.polygon([(8, 1), (12, 7), (12, 11), (8, 14), (3, 11), (4, 6)], fill="#e0602c", outline=ink)
    d.polygon([(8, 6), (10, 9), (9, 12), (6, 11), (6, 8)], fill="#ffc040")
    im.save(out_dir / "flame.png")

    # ---- sun
    im, d = icon_base()
    d.ellipse((4, 4, 11, 11), fill="#f0c060", outline=ink)
    for a, b in [((8, 1), (8, 3)), ((8, 12), (8, 14)), ((1, 8), (3, 8)), ((12, 8), (14, 8)),
                 ((3, 3), (4, 4)), ((11, 11), (12, 12)), ((12, 3), (11, 4)), ((4, 11), (3, 12))]:
        d.line([a, b], fill="#f0c060")
    im.save(out_dir / "sun.png")

    # ---- skull
    im, d = icon_base()
    d.ellipse((3, 2, 12, 11), fill="#e8e0cc", outline=ink)
    d.rectangle((5, 10, 10, 13), fill="#e8e0cc", outline=ink)
    d.rectangle((5, 5, 6, 7), fill=ink)
    d.rectangle((9, 5, 10, 7), fill=ink)
    d.line([(7, 9), (7, 9)], fill=ink)
    im.save(out_dir / "skull.png")

    # ---- scroll
    im, d = icon_base()
    d.rectangle((3, 3, 12, 12), fill="#f0dca8", outline=ink)
    d.ellipse((1, 2, 4, 5), fill="#d8b878", outline=ink)
    d.ellipse((11, 2, 14, 5), fill="#d8b878", outline=ink)
    d.line([(5, 6), (10, 6)], fill="#8a6a38")
    d.line([(5, 8), (10, 8)], fill="#8a6a38")
    d.line([(5, 10), (8, 10)], fill="#8a6a38")
    im.save(out_dir / "scroll.png")

    # ---- mountain / cliff
    im, d = icon_base()
    d.polygon([(1, 13), (6, 3), (9, 9), (11, 6), (15, 13)], fill="#9a8a6a", outline=ink)
    d.polygon([(5, 5), (6, 3), (7, 5)], fill="#f0eadc")
    im.save(out_dir / "mountain.png")

    # ---- arrows
    im, d = icon_base()
    d.polygon([(3, 4), (9, 8), (3, 12)], fill="#f4e6c8", outline=ink)
    im.save(out_dir / "arrow_right.png")
    im, d = icon_base()
    d.polygon([(4, 5), (12, 5), (8, 11)], fill="#f4e6c8", outline=ink)
    im.save(out_dir / "arrow_down.png")

    # ---- check / cross
    im, d = icon_base()
    d.line([(3, 8), (6, 12), (13, 4)], fill="#8ed06a", width=2)
    im.save(out_dir / "check.png")
    im, d = icon_base()
    d.line([(4, 4), (12, 12)], fill="#e05a5a", width=2)
    d.line([(12, 4), (4, 12)], fill="#e05a5a", width=2)
    im.save(out_dir / "cross.png")

    # ---- sword / shield
    im, d = icon_base()
    d.line([(3, 12), (11, 4)], fill="#d8e0e8", width=2)
    d.line([(2, 13), (4, 11)], fill="#8a5a2e")
    d.line([(5, 10), (7, 12)], fill="#c8a050")
    d.line([(11, 4), (13, 2)], fill="#f4f8ff")
    im.save(out_dir / "sword.png")

    im, d = icon_base()
    d.polygon([(8, 1), (14, 4), (12, 12), (8, 14), (4, 12), (2, 4)], fill="#6a8ab0", outline=ink)
    d.line([(8, 3), (8, 11)], fill="#b8d0e8")
    im.save(out_dir / "shield.png")

    # ---- bag
    im, d = icon_base()
    d.rectangle((3, 5, 12, 13), fill="#a87040", outline=ink)
    d.arc((5, 1, 10, 8), 180, 360, fill="#e0b070")
    d.rectangle((6, 8, 9, 9), fill="#e0b070", outline=ink)
    im.save(out_dir / "bag.png")

    # ---- potion
    im, d = icon_base()
    d.rectangle((6, 1, 9, 4), fill="#d8c8a8", outline=ink)
    d.ellipse((3, 5, 12, 14), fill="#c84a5a", outline=ink)
    d.line([(5, 7), (6, 7)], fill="#ff9aa6")
    im.save(out_dir / "potion.png")

    # ---- star
    im, d = icon_base()
    d.polygon([(8, 1), (10, 6), (15, 6), (11, 9), (13, 14), (8, 11), (3, 14), (5, 9), (1, 6), (6, 6)],
              fill="#f0c060", outline=ink)
    im.save(out_dir / "star.png")

    # ---- gear (settings)
    im, d = icon_base()
    for x, y in [(7, 0), (7, 13), (0, 7), (13, 7),
                 (2, 2), (11, 2), (2, 11), (11, 11)]:
        d.rectangle((x, y, x + 2, y + 2), fill="#e0aa4e", outline=ink)
    d.ellipse((2, 2, 13, 13), fill="#e0aa4e", outline=ink)
    d.ellipse((4, 4, 11, 11), fill="#e0aa4e")
    d.ellipse((6, 6, 9, 9), fill=ink)
    d.line([(4, 4), (6, 4)], fill="#f6d58a")
    im.save(out_dir / "gear.png")

    # ---- monitor (display)
    im, d = icon_base()
    d.rectangle((1, 2, 14, 10), fill="#d8d0c0", outline=ink)
    d.rectangle((2, 3, 13, 9), fill="#6f9ec8", outline=ink)
    d.rectangle((3, 4, 7, 5), fill="#b8e0f0")
    d.rectangle((6, 10, 9, 13), fill="#8a7a68", outline=ink)
    d.rectangle((4, 13, 11, 14), fill="#8a7a68", outline=ink)
    im.save(out_dir / "monitor.png")

    # ---- note (music)
    im, d = icon_base()
    d.rectangle((9, 2, 10, 10), fill="#e0aa4e", outline=ink)
    d.polygon([(10, 2), (13, 4), (13, 6), (10, 4)], fill="#e0aa4e", outline=ink)
    d.ellipse((3, 8, 8, 13), fill="#e0aa4e", outline=ink)
    d.ellipse((4, 9, 6, 11), fill="#f6d58a")
    im.save(out_dir / "note.png")

    # ---- volume (sound effects)
    im, d = icon_base()
    d.polygon([(2, 6), (5, 6), (9, 2), (9, 13), (5, 9), (2, 9)],
              fill="#d8d0c0", outline=ink)
    d.line([(3, 7), (3, 8)], fill="#f6d58a")
    d.arc((8, 4, 13, 11), -55, 55, fill="#e0aa4e", width=1)
    d.arc((10, 2, 15, 13), -55, 55, fill="#e0aa4e", width=1)
    im.save(out_dir / "volume.png")

    # ---- keyboard (controls)
    im, d = icon_base()
    d.rectangle((1, 4, 14, 13), fill="#5a4a3a", outline=ink)
    for x in (2, 5, 8, 11):
        d.rectangle((x, 6, x + 1, 7), fill="#f6d58a")
    for x in (2, 5, 8, 11):
        d.rectangle((x, 9, x + 1, 10), fill="#f6d58a")
    d.rectangle((3, 11, 12, 12), fill="#f6d58a")
    im.save(out_dir / "keyboard.png")


def build(root: Path, preview: bool) -> None:
    source = root / PACK
    if not (source / "License.txt").exists():
        raise SystemExit(f"missing Kenney pack: {source}")
    panel_src = Image.open(source / "Tiles/Small tiles/Thick outline/tile_0011.png").convert("RGBA")
    slot_src = Image.open(source / "Tiles/Small tiles/Thick outline/tile_0013.png").convert("RGBA")

    out = root / "src/uiassets"
    themes_dir = out / "themes"
    icons_dir = out / "icons"
    themes_dir.mkdir(parents=True, exist_ok=True)
    icons_dir.mkdir(parents=True, exist_ok=True)

    for t in THEMES:
        panel = recolor_by_luma(panel_src, [t.edge, t.fill, t.edge_light])
        panel.save(themes_dir / f"{t.key}_panel.png")

        button = recolor_by_luma(
            panel_src,
            [mix(t.edge, "#000000", 0.25), mix(t.fill, t.accent, 0.22), t.accent],
        )
        button.save(themes_dir / f"{t.key}_button.png")

        hover = recolor_by_luma(
            panel_src,
            [mix(t.accent, "#000000", 0.35), mix(t.fill, t.accent, 0.38), t.accent_light],
        )
        hover.save(themes_dir / f"{t.key}_button_hover.png")

        slot = recolor_by_luma(
            slot_src,
            [mix(t.edge, "#000000", 0.35), mix(t.fill, "#000000", 0.28), t.edge],
        )
        slot.save(themes_dir / f"{t.key}_slot.png")

    make_icons(icons_dir)
    shutil.copyfile(source / "License.txt", out / "KENNEY-LICENSE.txt")
    (out / "CREDITS.md").write_text(
        "# UI art credits\n\n"
        "- 9-slice panels/buttons/slots: Kenney, *UI Pack - Pixel Adventure* (CC0 1.0).\n"
        "  https://kenney.nl/assets/ui-pack-pixel-adventure\n"
        "- Recolours and the 16x16 icon set are original edits for Brain Quest Adventures.\n"
        "  Icons are generated by `tools/ui_kit.py`.\n"
        "- Title screen (`src/my2dgame/TitleScene.java`): a live native-scale render of\n"
        "  the game's own `forest` map through `tilemanager.drawView`. The wordmark is\n"
        "  drawn in-engine. No third-party background art ships.\n"
        "- Title font: **Pirata One**, SIL Open Font License 1.1. License text:\n"
        "  `src/Font/OFL-PirataOne.txt`.\n",
        encoding="utf-8",
    )

    print(f"wrote {len(THEMES) * 4} theme tiles + {len(list(icons_dir.glob('*.png')))} icons to {out}")

    if preview:
        prev = root / "tools/ui-preview"
        prev.mkdir(parents=True, exist_ok=True)
        scale = 4
        cell_w, cell_h = 300, 130
        sheet = Image.new("RGBA", (cell_w * 2 + 40, (cell_h + 20) * len(THEMES) + 20), (26, 28, 34, 255))
        d = ImageDraw.Draw(sheet)
        for i, t in enumerate(THEMES):
            y = 20 + i * (cell_h + 20)
            d.text((12, y - 12), t.key, fill=(240, 240, 250, 255))
            for j, (part, w) in enumerate([("panel", 260), ("button", 180), ("slot", 64)]):
                im = Image.open(themes_dir / f"{t.key}_{part}.png").convert("RGBA")
                # tiny 9-slice preview
                dst = Image.new("RGBA", (w, 64), (0, 0, 0, 0))
                inset = 5
                regions = [
                    (0, 0, inset, inset, 0, 0, inset, inset),
                    (16 - inset, 0, 16, inset, w - inset, 0, w, inset),
                    (0, 16 - inset, inset, 16, 0, 64 - inset, inset, 64),
                    (16 - inset, 16 - inset, 16, 16, w - inset, 64 - inset, w, 64),
                    (inset, 0, 16 - inset, inset, inset, 0, w - inset, inset),
                    (inset, 16 - inset, 16 - inset, 16, inset, 64 - inset, w - inset, 64),
                    (0, inset, inset, 16 - inset, 0, inset, inset, 64 - inset),
                    (16 - inset, inset, 16, 16 - inset, w - inset, inset, w, 64 - inset),
                    (inset, inset, 16 - inset, 16 - inset, inset, inset, w - inset, 64 - inset),
                ]
                for sx1, sy1, sx2, sy2, dx1, dy1, dx2, dy2 in regions:
                    part_im = im.crop((sx1, sy1, sx2, sy2)).resize((dx2 - dx1, dy2 - dy1), Image.NEAREST)
                    dst.alpha_composite(part_im, (dx1, dy1))
                sheet.alpha_composite(dst.resize((w * 2, 128), Image.NEAREST), (12 + j * 300, y))
        sheet.save(prev / "themes.png")

        icons = sorted(icons_dir.glob("*.png"))
        icols = 8
        isheet = Image.new("RGBA", (icols * 80, ((len(icons) + icols - 1) // icols) * 80), (26, 28, 34, 255))
        for i, p in enumerate(icons):
            im = Image.open(p).convert("RGBA").resize((64, 64), Image.NEAREST)
            isheet.alpha_composite(im, ((i % icols) * 80 + 8, (i // icols) * 80 + 8))
        isheet.save(prev / "icons.png")
        print(f"preview -> {prev}")


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--root", default=str(Path(__file__).resolve().parent.parent))
    ap.add_argument("--preview", action="store_true")
    args = ap.parse_args()
    build(Path(args.root), args.preview)


if __name__ == "__main__":
    main()
