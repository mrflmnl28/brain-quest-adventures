#!/usr/bin/env python3
"""
Pack character / monster / NPC / object sprites into a shared atlas.

Keys are the same resource paths Entity.setup() uses, e.g.
  playerpic/FRONT/FIGHTER FRONT1
  monsterpics/Orc BACK1
  npc/Monk BACK1
  objects/axe

Large images (backgrounds, portraits) are left out and keep loading normally.
"""
from __future__ import annotations

import argparse
import hashlib
import sys
from collections import Counter
from pathlib import Path

from PIL import Image

PAGE = 2048
PADDING = 2
FOLDERS = ("playerpic", "monsterpics", "npc", "objects")
MAX_DIM = 256


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--root", default=r"D:\My2dGame")
    args = ap.parse_args()
    root = Path(args.root)
    src = root / "src"
    out_dir = src / "sprites" / "atlas"
    out_dir.mkdir(parents=True, exist_ok=True)

    entries: list[tuple[str, Path, Image.Image]] = []
    skipped_large: list[str] = []
    counts: Counter[str] = Counter()

    for folder in FOLDERS:
        base = src / folder
        if not base.exists():
            continue
        for path in sorted(base.rglob("*.png")):
            im = Image.open(path).convert("RGBA")
            if im.width > MAX_DIM or im.height > MAX_DIM:
                skipped_large.append(f"{path.relative_to(src).as_posix()}:{im.width}x{im.height}")
                continue
            key = path.relative_to(src).with_suffix("").as_posix()
            entries.append((key, path, im))
            counts[folder] += 1

    print(f"sprites found: {len(entries)}")
    for folder, n in sorted(counts.items()):
        print(f"  {folder}: {n}")
    if skipped_large:
        print(f"skipped large images: {len(skipped_large)}")
        for s in skipped_large[:10]:
            print("  " + s)

    # Pixel-hash dedupe. Most NPC idle frames repeat the same image.
    by_hash: dict[str, Image.Image] = {}
    key_to_hash: dict[str, str] = {}
    for key, _path, im in entries:
        h = hashlib.md5(im.tobytes()).hexdigest()
        key_to_hash[key] = h
        if h not in by_hash:
            by_hash[h] = im

    unique = sorted(by_hash.items(), key=lambda kv: (kv[1].height, kv[1].width), reverse=True)
    print(f"unique sprite images: {len(unique)} (collapsed {len(entries)-len(unique)})")

    pages: list[Image.Image] = []
    regions: dict[str, tuple[int, int, int, int, int]] = {}

    page = Image.new("RGBA", (PAGE, PAGE), (0, 0, 0, 0))
    pages.append(page)
    x = PADDING
    y = PADDING
    shelf_h = 0

    for h, im in unique:
        w, ht = im.size
        if x + w + PADDING > PAGE:
            x = PADDING
            y += shelf_h + PADDING
            shelf_h = 0
        if y + ht + PADDING > PAGE:
            page = Image.new("RGBA", (PAGE, PAGE), (0, 0, 0, 0))
            pages.append(page)
            x = PADDING
            y = PADDING
            shelf_h = 0
        page.paste(im, (x, y))
        regions[h] = (len(pages) - 1, x, y, w, ht)
        x += w + PADDING
        shelf_h = max(shelf_h, ht)

    for i, pg in enumerate(pages):
        pg.save(out_dir / f"sprites-{i}.png", optimize=True)

    lines = [
        "# my2d sprite atlas v1",
        f"pages\t{len(pages)}",
    ]
    for i in range(len(pages)):
        lines.append(f"page\t{i}\tsprites-{i}.png\t{PAGE}\t{PAGE}")
    lines.append(f"sprites\t{len(entries)}")
    for key, _path, _im in entries:
        h = key_to_hash[key]
        p, sx, sy, sw, sh = regions[h]
        lines.append(f"{key}\t{p}\t{sx}\t{sy}\t{sw}\t{sh}")
    (out_dir / "sprites-atlas.txt").write_text("\n".join(lines) + "\n", encoding="utf-8")

    report = [
        f"sprites found: {len(entries)}",
        f"unique images: {len(unique)}",
        f"collapsed duplicates: {len(entries)-len(unique)}",
        f"pages: {len(pages)} x {PAGE}x{PAGE}",
        f"skipped large: {len(skipped_large)}",
    ]
    if skipped_large:
        report.append("skipped list: " + ", ".join(skipped_large))
    (out_dir / "sprites-atlas-report.txt").write_text("\n".join(report) + "\n", encoding="utf-8")

    print(f"wrote {len(pages)} pages + manifest to {out_dir}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
