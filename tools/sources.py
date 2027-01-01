"""Pinned sources. Change a commit here to take in a newer version."""
import io, pathlib, tarfile, urllib.request

ROOT = pathlib.Path(__file__).resolve().parent.parent
CACHE = ROOT / "build" / "sources"
CLIPS_COMMIT = "81c9cb34836166ff67e7ca2572e487a788b3975a"
DETAILS_COMMIT = "c461d622fa3788ce51f6ace7cfb3131d110ecdc7"


def _get(url):
    with urllib.request.urlopen(url) as reply:
        return reply.read()


def clips():
    """Folder of cihataykas/talktofit-3d-exercises (MIT)."""
    folder = CACHE / f"clips-{CLIPS_COMMIT[:8]}"
    if not folder.exists():
        raw = _get(f"https://codeload.github.com/cihataykas/talktofit-3d-exercises/tar.gz/{CLIPS_COMMIT}")
        part = folder.with_suffix(".part")
        with tarfile.open(fileobj=io.BytesIO(raw)) as tar:
            tar.extractall(part, **({"filter": "data"} if hasattr(tarfile, "data_filter") else {}))
        next(part.iterdir()).rename(folder)
        part.rmdir()
    return folder


def details():
    """Text data by MoveKit (CC BY 4.0) from hasaneyldrm/exercises-dataset."""
    file = CACHE / f"details-{DETAILS_COMMIT[:8]}.json"
    if not file.exists():
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_bytes(_get(f"https://raw.githubusercontent.com/hasaneyldrm/exercises-dataset/{DETAILS_COMMIT}/data/exercises.json"))
    return file
