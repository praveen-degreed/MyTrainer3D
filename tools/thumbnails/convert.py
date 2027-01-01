"""Turns captured pictures into the small ones inside the app. Run: python3 convert.py <folder of 400x440 PNG files>"""
import pathlib, sys
from PIL import Image

out = pathlib.Path(__file__).resolve().parents[2] / "core/data/src/main/assets/thumbs"
out.mkdir(parents=True, exist_ok=True)
for f in sorted(pathlib.Path(sys.argv[1]).glob("*.png")):
    picture = Image.open(f).convert("RGBA")
    picture.crop((0, 20, 400, 420)).resize((240, 240), Image.LANCZOS).save(out / f"{f.stem}.webp", quality=72, method=6)
print(len(list(out.iterdir())), "pictures,", sum(f.stat().st_size for f in out.iterdir()) // 1024, "KB")
