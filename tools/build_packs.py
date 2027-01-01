"""Writes the 3D packs the app downloads once. Run: python3 tools/build_packs.py

The same input always gives the same bytes. A pack's name contains its hash, so an app update downloads only changed packs.
Leave old packs in place while older app versions are in use.
"""
import hashlib, json, zipfile
from sources import ROOT, clips

OUT = ROOT / "3d"
MANIFEST = ROOT / "core/download/src/main/assets/packs.json"
PER_PACK = 80  # exercises, both bodies

data = clips() / "data"
groups = {"shared": sorted(p for d in ("rigs", "skins", "equipment") for p in (data / d).iterdir() if p.is_file())}
ids = sorted(e["id"] for e in json.loads((data / "catalog.json").read_text()))
for n in range(0, len(ids), PER_PACK):
    groups[f"clips-{n // PER_PACK + 1:02}"] = [data / f"clips/{i}-{b}.bin" for i in ids[n:n + PER_PACK] for b in ("male", "female")]

OUT.mkdir(exist_ok=True)
packs = []
for name, files in groups.items():
    part = OUT / "part"
    with zipfile.ZipFile(part, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for f in files:
            entry = zipfile.ZipInfo(str(f.relative_to(data)), (2026, 1, 1, 0, 0, 0))
            entry.compress_type = zipfile.ZIP_DEFLATED
            z.writestr(entry, f.read_bytes())
    sha = hashlib.sha256(part.read_bytes()).hexdigest()
    file = part.rename(OUT / f"{name}-{sha[:8]}.zip")
    packs.append({"file": file.name, "bytes": file.stat().st_size, "unpackedBytes": sum(f.stat().st_size for f in files), "sha256": sha})
    print(f"{file.name}  {packs[-1]['bytes'] / 1e6:.1f} MB")
MANIFEST.write_text(json.dumps({"packs": packs}, indent=1) + "\n")
print(f"total {sum(p['bytes'] for p in packs) / 1e6:.0f} MB, unpacked {sum(p['unpackedBytes'] for p in packs) / 1e6:.0f} MB")
