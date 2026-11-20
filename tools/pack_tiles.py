#!/usr/bin/env python3
"""
Pack every tile registered in tilemanager.java into deduplicated atlas pages.

Input : src/tilemanager.java setup(id, "name", collision) calls + src/tilepics/*.png
Output: src/tiles/atlas/tiles-0.png ... tiles-atlas.txt ... tiles-atlas.csv

The atlas keeps the original numeric tile IDs so map files do not change.
"""
from __future__ import annotations

import argparse
import csv
import hashlib
import re
import sys
from collections import Counter, OrderedDict
from pathlib import Path

from PIL import Image

TILE = 48
PADDING = 2          # 1px border + 1px gap
PAGE = 2048
CELL = TILE + PADDING
PER_ROW = (PAGE - PADDING) // CELL
CAPACITY = PER_ROW * PER_ROW

SETUP_RE = re.compile(
    r'setup\(\s*(\d+)\s*,\s*"([^"]+)"\s*,\s*(true|false)\s*\)'
)


def load_tile(path: Path) -> Image.Image:
    im = Image.open(path).convert("RGBA")
    if im.size != (TILE, TILE):
        # Old 16x16 tiles are upscaled with nearest-neighbour, never blurred.
        im = im.resize((TILE, TILE), Image.Resampling.NEAREST)
    return im


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--root", default=r"D:\My2dGame")
    args = ap.parse_args()
    root = Path(args.root)
    manager = root / "src" / "tiles" / "tilemanager.java"
    tile_dir = root / "src" / "tilepics"
    out_dir = root / "src" / "tiles" / "atlas"
    out_dir.mkdir(parents=True, exist_ok=True)

    text = manager.read_text(encoding="utf-8", errors="replace")
    calls = SETUP_RE.findall(text)
    manifest = out_dir / "tiles-atlas.txt"
    if not calls and manifest.exists():
        # tilemanager is already manifest-driven; reuse its ids/names as the
        # definition list so the atlas can be rebuilt at any time.
        for raw in manifest.read_text(encoding="utf-8").splitlines():
            p = raw.split("\t")
            if len(p) >= 8 and p[0].isdigit():
                calls.append((p[0], p[7], "true" if p[6] == "1" else "false"))
        print(f"definitions from manifest: {len(calls)}")
    if not calls:
        print("No setup(id, name, collision) calls or manifest definitions found", file=sys.stderr)
        return 2

    print(f"setup calls: {len(calls)}")

    # id -> (name, collision). Later calls win, matching the current runtime.
    registered: "OrderedDict[int, tuple[str, bool]]" = OrderedDict()
    duplicate_ids = Counter()
    for sid, name, collision in calls:
        tid = int(sid)
        if tid in registered:
            duplicate_ids[tid] += 1
        registered[tid] = (name, collision == "true")

    # Pixel-hash dedupe: many "different" filenames are the same image.
    by_hash: dict[str, Image.Image] = {}
    hash_to_ids: dict[str, list[int]] = {}
    hash_to_names: dict[str, list[str]] = {}
    hash_opaque: dict[str, bool] = {}
    missing: list[str] = []
    bad_size: list[str] = []
    name_to_hash: dict[str, str] = {}

    for tid, (name, _collision) in registered.items():
        if name in name_to_hash:
            continue
        path = tile_dir / f"{name}.png"
        if not path.exists():
            missing.append(name)
            continue
        im = load_tile(path)
        if im.size != (TILE, TILE):
            bad_size.append(f"{name}:{im.size}")
        h = hashlib.md5(im.tobytes()).hexdigest()
        name_to_hash[name] = h
        if h not in by_hash:
            by_hash[h] = im
            # Fully opaque tiles can be blitted with AlphaComposite.Src,
            # which is roughly twice as fast as SrcOver on large surfaces.
            hash_opaque[h] = im.getchannel("A").getextrema()[0] == 255
        hash_to_ids.setdefault(h, []).append(tid)
        hash_to_names.setdefault(h, []).append(name)

    unique = list(by_hash.items())
    print(f"registered ids: {len(registered)}")
    print(f"unique tile images: {len(unique)}")
    print(f"duplicate ids: {len(duplicate_ids)}")
    print(f"missing images: {len(missing)}")
    if missing:
        print("  " + ", ".join(missing[:15]) + (" ..." if len(missing) > 15 else ""))

    # Greedy shelf pack. All tiles are 48x48, so a grid is enough.
    page_count = (len(unique) + CAPACITY - 1) // CAPACITY
    pages = [Image.new("RGBA", (PAGE, PAGE), (0, 0, 0, 0)) for _ in range(page_count)]
    regions: dict[str, tuple[int, int, int]] = {}

    for i, (h, im) in enumerate(unique):
        page = i // CAPACITY
        slot = i % CAPACITY
        col = slot % PER_ROW
        row = slot // PER_ROW
        x = PADDING + col * CELL
        y = PADDING + row * CELL
        pages[page].paste(im, (x, y))
        regions[h] = (page, x, y)

    # Write pages.
    for i, page in enumerate(pages):
        page.save(out_dir / f"tiles-{i}.png", optimize=True)

    # Write manifest.
    lines = [
        "# my2d tile atlas v1",
        f"pages\t{page_count}",
    ]
    for i in range(page_count):
        lines.append(f"page\t{i}\ttiles-{i}.png\t{PAGE}\t{PAGE}")
    lines.append(f"tiles\t{len(registered)}")
    for tid, (name, collision) in registered.items():
        h = name_to_hash.get(name)
        if h is None:
            # Missing image: point at a blank cell on page 0 and mark it.
            lines.append(f"{tid}\t-1\t0\t0\t{TILE}\t{TILE}\t{1 if collision else 0}\t{name}\t0")
            continue
        page, x, y = regions[h]
        lines.append(
            f"{tid}\t{page}\t{x}\t{y}\t{TILE}\t{TILE}\t{1 if collision else 0}\t{name}"
            f"\t{1 if hash_opaque.get(h, True) else 0}"
        )
    (out_dir / "tiles-atlas.txt").write_text("\n".join(lines) + "\n", encoding="utf-8")

    # Human-readable report.
    with (out_dir / "tiles-atlas.csv").open("w", newline="", encoding="utf-8") as fh:
        w = csv.writer(fh)
        w.writerow(["id", "name", "page", "x", "y", "w", "h", "collision", "duplicate_count"])
        for tid, (name, collision) in registered.items():
            h = name_to_hash.get(name)
            if h is None:
                w.writerow([tid, name, -1, 0, 0, TILE, TILE, int(collision), duplicate_ids.get(tid, 0)])
            else:
                page, x, y = regions[h]
                w.writerow([tid, name, page, x, y, TILE, TILE, int(collision), duplicate_ids.get(tid, 0)])

    report = [
        f"setup calls: {len(calls)}",
        f"registered ids: {len(registered)}",
        f"unique pixel images: {len(unique)}",
        f"non-opaque images: {sum(1 for v in hash_opaque.values() if not v)}",
        f"duplicate files collapsed: {len(name_to_hash) - len(unique)}",
        f"pages: {page_count} x {PAGE}x{PAGE}",
        f"capacity per page: {CAPACITY}",
        f"duplicate ids: {len(duplicate_ids)}",
        f"missing images: {len(missing)}",
    ]
    if duplicate_ids:
        report.append("duplicate id list: " + ", ".join(f"{k}x{v+1}" for k, v in duplicate_ids.items()))
    if missing:
        report.append("missing list: " + ", ".join(missing))
    (out_dir / "tiles-atlas-report.txt").write_text("\n".join(report) + "\n", encoding="utf-8")

    print(f"wrote {page_count} pages + manifest to {out_dir}")
    print(f"  unique={len(unique)} collapsed={len(name_to_hash)-len(unique)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
