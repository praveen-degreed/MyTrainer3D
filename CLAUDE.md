# MyTrainer3D

A free, offline Android fitness app. No login, server, ads or tracking. Shared through GitHub Releases, not the Play Store.
What to build and what is still undecided: `docs/PLAN.md`. Read it before starting a feature.

Status: steps 1 and 2 of the build order are done (exercises in 3D, weekly planner).

## Stack
Kotlin, Jetpack Compose, coroutines and Flow, DataStore for small choices and for the plan, which is one file. Room comes with workout history. Android 12 and newer.

## Two versions
`full` is the main one: the 3D files are inside and it works with no internet. `small` downloads them once. Only `Exercise3dFiles` knows the difference. Every feature must work offline.

## Commands
- `./gradlew test lint assembleFullDebug`
- `python3 tools/import_exercises.py` writes the exercise list. `python3 tools/build_packs.py` writes the 3D packs in `3d/`.
- To test the 3D download from this computer: serve `3d/` on port 8099, run `adb reverse tcp:8099 tcp:8099`, and build with `-Papp.packsUrl=http://localhost:8099/`. Use `assembleSmallDebug`.

## Modules
| Module | Owns |
|---|---|
| `:app` | Start-up, navigation, wiring. No screens or rules. |
| `:core:model` | Plain Kotlin types and rules. No Android imports. |
| `:core:data` | Room, bundled data, repositories, backup. The only module that stores user data. |
| `:core:ui` | Theme, tokens and shared components. |
| `:core:player3d` | The only module that touches the 3D player. |
| `:core:download` | The one-time 3D download, and later the app update. The only module that uses the network. It keeps the 3D files. |
| `:third_party:exercise-player` | The copied 3D player. Never edited here. |
| `:feature:*` | One screen area each: `setup`, `exercises`, `plan` (week, day, templates) and `about` (credits and licences) now; `today`, `workout`, `diet`, `progress`, `settings` later. |

Shared Gradle setup is in `build-logic`: `fitness.library`, `fitness.compose` and `fitness.feature`. A module's build file lists only what is special about it.

Rules:
- Features depend on `core`, never on each other. Navigation between them goes through `:app`.
- Each screen has one ViewModel with one immutable UI state. Composables only draw state and send events.
- Rules such as streaks, sets per muscle and plan edits live in `:core:model` as tested functions.

## No repeated code
- Search for an existing type, function or component before writing one. Extend it when it fits.
- When the same logic is needed in a second place, move it to the right `core` module in the same change.
- Weekly workouts and weekly meals share one week-schedule model, `WeekSchedule`: repeating weeks, per-week changes, and "this week" or "all future weeks" edits. Never write it twice.
- Colours, sizes and text styles come from `:core:ui`. Words on screen come from `strings.xml`.
- Do not add an abstraction for something used once.

## Done means
Build, unit tests and lint pass, the change was seen working on a device or emulator, and the report says what was not checked.

## Never
- Commit signing keys, passwords or personal data.
- Send user data off the phone.
- Ship something new without its credit on the About screen and in `NOTICE.md`, and its licence text in `third_party/assets/licences/`.
- Use the TalktoFit name or logo, or MoveKit's videos and images.

## Skills
`add-feature`, `exercise-data`, `app-ui`, `plans-and-meals`, `release-app` in `.claude/skills/`.
