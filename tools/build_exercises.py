#!/usr/bin/env python3
"""Buduje app/src/main/assets/exercises.json + zdjęcia WebP z free-exercise-db (Unlicense).

Użycie: python3 -I tools/build_exercises.py tools/.cache/fedb
(źródło: git clone --depth 1 https://github.com/yuhonas/free-exercise-db tools/.cache/fedb)
"""
import json, subprocess, sys
from pathlib import Path

PATTERNS = {"squat", "hinge", "lunge", "push_horizontal", "push_vertical", "pull_horizontal",
            "pull_vertical", "core", "carry", "conditioning", "mobility"}
EQUIPMENT = {"bodyweight", "kettlebell", "bands", "dumbbell", "barbell", "ez_bar", "cable", "machine",
             "pullup_bar", "dip_bars", "bench", "box", "medicine_ball", "exercise_ball", "foam_roll",
             "sled", "cardio_machine", "battle_rope", "jump_rope"}

root = Path(__file__).resolve().parent.parent
src = Path(sys.argv[1]).resolve()
assets = root / "app/src/main/assets"
img_out = assets / "img"

db = {x["id"]: x for x in json.loads((src / "dist/exercises.json").read_text())}
out, errors = [], []
for ln, line in enumerate((root / "tools/exercises_pl.tsv").read_text().splitlines(), 1):
    if not line.strip() or line.startswith("#"):
        continue
    cols = line.split("|")
    if len(cols) != 8:
        errors.append(f"linia {ln}: {len(cols)} kolumn"); continue
    eid, name_pl, pattern, role, mode, uni, equip, cue = (c.strip() for c in cols)
    src_ex = db.get(eid)
    if not src_ex: errors.append(f"linia {ln}: brak id {eid} w bazie"); continue
    if pattern not in PATTERNS: errors.append(f"linia {ln}: wzorzec {pattern}")
    if role not in ("main", "accessory"): errors.append(f"linia {ln}: role {role}")
    if mode not in ("r", "t"): errors.append(f"linia {ln}: mode {mode}")
    equipment = [e.strip() for e in equip.split(",")]
    for group in equipment:
        for e in group.split("/"):
            if e not in EQUIPMENT: errors.append(f"linia {ln}: sprzęt {e}")
    if len(src_ex["images"]) < 2: errors.append(f"linia {ln}: {eid} ma <2 zdjęć")
    out.append({
        "id": eid, "namePl": name_pl, "nameEn": src_ex["name"], "pattern": pattern,
        "role": role, "mode": "time" if mode == "t" else "reps", "unilateral": uni == "1",
        "equipment": equipment, "cue": cue,
        "primaryMuscles": src_ex["primaryMuscles"], "level": src_ex["level"],
        "images": [f"img/{eid}/0.webp", f"img/{eid}/1.webp"],
    })

ids = [e["id"] for e in out]
dups = {i for i in ids if ids.count(i) > 1}
if dups: errors.append(f"duplikaty: {dups}")
if errors:
    print("\n".join(errors)); sys.exit(1)

img_out.mkdir(parents=True, exist_ok=True)
for e in out:
    d = img_out / e["id"]; d.mkdir(exist_ok=True)
    for i, rel in enumerate(db[e["id"]]["images"][:2]):
        dst = d / f"{i}.webp"
        if dst.exists(): continue
        subprocess.run(["magick", str(src / "exercises" / rel), "-resize", "400x400>", "-strip",
                        "-quality", "72", str(dst)], check=True)

(assets / "exercises.json").write_text(json.dumps(
    {"schemaVersion": 1, "source": "free-exercise-db (Unlicense), github.com/yuhonas/free-exercise-db",
     "exercises": out}, ensure_ascii=False, indent=1))
from collections import Counter
print(len(out), "ćwiczeń;", dict(Counter(e["pattern"] for e in out)))
