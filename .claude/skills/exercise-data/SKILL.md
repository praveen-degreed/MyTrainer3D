---
name: exercise-data
description: Imports, updates or repairs the exercise list and 3D files, and keeps their licences correct. Use when touching exercise names, muscles, levels, steps, mistakes, 3D clips or the credits page.
---

# Exercise data

| Data | Source | Licence |
|---|---|---|
| 3D clips, body models, names, muscle shares, mistakes | github.com/cihataykas/talktofit-3d-exercises | MIT. Name and logo excluded. |
| Gym machines in those clips | gym3d, by devteamdrew | MIT. Ship its licence text. |
| Level, equipment, movement, steps | github.com/hasaneyldrm/exercises-dataset, `data/` by MoveKit | CC BY 4.0. Credit "© MoveKit (https://movekit.com)" and say it was changed. |

MoveKit's videos and images are not covered. Do not use them.

## Rules
- One import script produces the bundled data. Never edit its output by hand.
- Pin the exact source commit in the script so the result can be repeated.
- The TalktoFit `id` is the key everywhere, including saved history. Never rename or reuse one.
- Match MoveKit by id, then name, then alias. Put hand fixes in one overrides file with a reason. 11 exercises had no match on 1 January 2027.
- A missing level stays "Level not set". Do not guess it.

`tools/import_exercises.py` writes the list, `tools/build_packs.py` the 3D packs, `tools/sources.py` holds the pinned commits. Small pictures come from `tools/thumbnails/`.

Keep the order and repeats of `muscles`: the 3D player finds a muscle by its place in the list. Keep old packs in `3d/` while app versions that use them are in use.

## Checks the script must make
684 unique ids, a clip for each body, every muscle name mapped to a group, every template exercise present (add this check when templates are built), and a list of anything unmatched. Fail the build if a check fails.

Recheck the licences at the source before each public release.
