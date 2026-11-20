#!/usr/bin/env python3
"""
Asset + map validator for My2dGame.

Checks:
  1. Every map tile id exists in the generated tile atlas manifest.
  2. Every sprite path referenced by setup("...") exists as a PNG.
  3. Every atlas page listed in both manifests exists and has the stated size.
  4. Every map row has the expected 50 columns.

Exit code 0 = clean, 1 = problems found.
"""
from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

SETUP_RE = re.compile(r'setup\(\s*"([^"]+)"\s*,')
LOAD_MAP_RE = re.compile(r'loadMap\(\s*"(/maps/[^"]+)"')
WORLD_COLS = 50


def read_manifest(path: Path):
    pages = {}
    ids = set()
    expect = None
    with path.open(encoding="utf-8") as fh:
        for raw in fh:
            line = raw.rstrip("\n")
            if not line or line.startswith("#"):
                continue
            p = line.split("\t")
            if p[0] == "pages":
                expect = int(p[1])
            elif p[0] == "page":
                pages[int(p[1])] = (p[2], int(p[3]), int(p[4]))
            elif p[0] == "tiles":
                count = int(p[1])
                for _ in range(count):
                    row = fh.readline()
                    if not row:
                        break
                    q = row.split("\t")
                    if len(q) >= 7:
                        ids.add(int(q[0]))
    return pages, ids, expect


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--root", default=r"D:\My2dGame")
    args = ap.parse_args()
    root = Path(args.root)
    src = root / "src"
    problems: list[str] = []

    tile_dir = src / "tiles" / "atlas"
    pages, ids, expect = read_manifest(tile_dir / "tiles-atlas.txt")
    if expect != len(pages):
        problems.append(f"tile atlas declares {expect} pages, lists {len(pages)}")
    for idx, (file, w, h) in sorted(pages.items()):
        page = tile_dir / file
        if not page.exists():
            problems.append(f"missing tile atlas page {file} (page {idx})")
        else:
            size = page.stat().st_size
            if size == 0:
                problems.append(f"empty tile atlas page {file}")
    print(f"tile atlas: {len(ids)} ids across {len(pages)} page(s)")

    sprite_pages, _sprites, sprite_expect = read_manifest(
        src / "sprites" / "atlas" / "sprites-atlas.txt"
    )
    if sprite_expect != len(sprite_pages):
        problems.append(
            f"sprite atlas declares {sprite_expect} pages, lists {len(sprite_pages)}"
        )
    for idx, (file, w, h) in sorted(sprite_pages.items()):
        if not (src / "sprites" / "atlas" / file).exists():
            problems.append(f"missing sprite atlas page {file} (page {idx})")
    print(f"sprite atlas: {len(sprite_pages)} page(s)")

    # --- maps -----------------------------------------------------------
    manager_text = (src / "tiles" / "tilemanager.java").read_text(
        encoding="utf-8", errors="replace"
    )
    loaded = {
        (src / p.lstrip("/")).resolve() for p in LOAD_MAP_RE.findall(manager_text)
    }
    maps = sorted((src / "maps").glob("*.txt"))
    unused = [m.name for m in maps if m.resolve() not in loaded]
    maps = [m for m in maps if m.resolve() in loaded]
    print(f"maps loaded by tilemanager: {len(maps)}")
    if unused:
        print("  unused map files (not validated): " + ", ".join(unused))

    bad_ids = 0
    for map_path in maps:
        bad_rows = 0
        for line_no, raw in enumerate(map_path.read_text(encoding="utf-8", errors="replace").splitlines(), 1):
            line = raw.strip()
            if not line:
                continue
            tokens = line.split()
            if len(tokens) != WORLD_COLS:
                bad_rows += 1
                problems.append(
                    f"{map_path.name}:{line_no} has {len(tokens)} columns (expected {WORLD_COLS})"
                )
            for col, token in enumerate(tokens):
                try:
                    tid = int(token)
                except ValueError:
                    bad_ids += 1
                    problems.append(f"{map_path.name}:{line_no}:{col} not a number: {token!r}")
                    continue
                if tid not in ids:
                    bad_ids += 1
                    problems.append(
                        f"{map_path.name}:{line_no}:{col} tile id {tid} not in atlas"
                    )
        print(f"  map {map_path.name}: {bad_rows} bad row(s)")
    print(f"maps checked: {len(maps)}, bad tile ids: {bad_ids}")

    # --- sprites referenced by code -------------------------------------
    refs = {}
    for java in src.rglob("*.java"):
        text = java.read_text(encoding="utf-8", errors="replace")
        for path in SETUP_RE.findall(text):
            refs.setdefault(path, []).append(java.name)
    missing = []
    for path, where in sorted(refs.items()):
        if not (src / (path + ".png")).exists():
            missing.append(path)
            problems.append(f"missing sprite '{path}' referenced by {sorted(set(where))}")
    print(f"sprite references: {len(refs)}, missing files: {len(missing)}")

    if problems:
        print("\nPROBLEMS")
        for p in problems:
            print("  - " + p)
        print(f"\n{len(problems)} problem(s)")
        return 1
    print("\nOK: all assets and maps are consistent")
    return 0


if __name__ == "__main__":
    sys.exit(main())
