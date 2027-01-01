"""Writes the bundled exercise list. Run: python3 tools/import_exercises.py"""
import json, re, sys
from sources import ROOT, clips, details

OUT = ROOT / "core/data/src/main/assets/exercises.json"
MODEL = ROOT / "core/model/src/main/kotlin/app/fitness/core/model/MuscleGroup.kt"
OVERRIDES = json.loads((ROOT / "tools/overrides.json").read_text())


def key(name):
    return " ".join(sorted(w.rstrip("s") for w in re.findall(r"[a-z0-9]+", name.lower())))


catalog = json.loads((clips() / "data/catalog.json").read_text())
found = json.loads(details().read_text())
by_id = {e["slug"]: e for e in found}
by_name, by_alias = {}, {}
for e in found:
    by_name.setdefault(key(e["name"]), e)
    for alias in e.get("aliases") or []:
        by_alias.setdefault(key(alias), e)

result, unmatched = [], []
for e in catalog:
    name = key(e["name"])
    extra = by_id.get(OVERRIDES.get(e["id"], {}).get("match", e["id"])) or by_name.get(name) or by_alias.get(name)
    if not extra:
        unmatched.append(e["id"])
        extra = {}
    result.append({
        "id": e["id"],
        "name": e["name"],
        "frames": e["frames"],
        "fps": e["fps"],
        "level": extra["difficulty"].capitalize() if extra else None,
        "equipment": extra.get("equipment") or [],
        "movement": (extra.get("movementPattern") or [None])[0],
        # The player finds a muscle by its place in this list, so the order and repeats must stay.
        "muscles": [{"name": m["name"], "share": m["share"]} for m in e["muscles"]],
        "mistakes": [{"id": m["id"], "region": m["region"], "label": m["label"]} for m in e["mistakes"]],
        "steps": extra.get("instructions") or [],
    })

problems = []
if len(result) != 684 or len({e["id"] for e in result}) != 684:
    problems.append(f"expected 684 unique exercises, found {len(result)}")
for e in result:
    for body in ("male", "female"):
        if not (clips() / f"data/clips/{e['id']}-{body}.bin").exists():
            problems.append(f"{e['id']} has no {body} clip")
known = set(re.findall(r'"([^"]+)"', MODEL.read_text()))
problems += [f"muscle without a group: {m}" for m in {m["name"] for e in result for m in e["muscles"]} - known]
if problems:
    sys.exit("\n".join(problems))
OUT.write_text(json.dumps(result, ensure_ascii=False, separators=(",", ":")))
print(f"{len(result)} exercises, {OUT.stat().st_size // 1024} KB. Without level and steps ({len(unmatched)}): {', '.join(unmatched)}")
