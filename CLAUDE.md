# MyTrainer3D

A free, offline Android fitness app. No server, ads or tracking. Google login is optional: everything works without it. Shared through GitHub Releases, with a version for Google Play.
What to build and what is still undecided: `docs/PLAN.md`. Read it before starting a feature.

Status: all 8 steps of the build order are done. Screens stay very simple: one question and one main button, and everything else one tap away.

## Stack
Kotlin, Jetpack Compose, coroutines and Flow, DataStore for everything the user saves: small choices, and one JSON file each for the plan, the meals, the workout that is going on, the finished workouts and the daily diary (`jsonStore`, and `LiveFile` for what changes while typing). No database. Android 12 and newer.

## Three versions
`full` is the main one: the 3D files are inside and it works with no internet. `small` downloads them once. Only `Exercise3dFiles` knows the difference. `play` is `full` for Google Play: it has no updater of its own, because Play forbids one. The updater is in `app/src/github`, which only `full` and `small` use. Every feature must work offline.

## Commands
- `./gradlew test lint assembleFullDebug`
- `python3 tools/import_exercises.py` writes the exercise list. `python3 tools/build_packs.py` writes the 3D packs in `3d/`.
- To test the 3D download from this computer: serve `3d/` on port 8099, run `adb reverse tcp:8099 tcp:8099`, and build with `-Papp.packsUrl=http://localhost:8099/`. Use `assembleSmallDebug`.
- To test the app update: serve a copy of GitHub's answer as `latest.json` the same way, and build with `-Papp.releasesUrl=http://localhost:8099/latest.json`. `-Papp.versionCode` and `-Papp.versionName` make a newer one.
- Every change is a pull request to `main`. GitHub runs the tests on it. A tag `v<version>` on `main` makes the release (`.github/workflows/release.yml`).
- The Play listing, its pictures and the steps are in `docs/play/`. The privacy policy is `docs/privacy.html`: change it when the app starts to keep or send something new.
- The landing page is `docs/index.html`, with its files in `docs/site/`. GitHub Pages serves `docs/` from `main`. It has no scripts and loads nothing from other sites. Its pictures are real app screens: take them again when a screen changes. `pitch.mp4` is the product video, with `pitch.vtt` as its subtitles and `pitch.webp` as its first picture.

## Modules
| Module | Owns |
|---|---|
| `:app` | Start-up, navigation, wiring. No screens or rules. |
| `:core:model` | Plain Kotlin types and rules. No Android imports. |
| `:core:data` | User files, bundled data, repositories, backup. The only module that stores user data. |
| `:core:ui` | Theme, tokens and shared components. |
| `:core:player3d` | The only module that touches the 3D player. |
| `:core:download` | The one-time 3D download and the app update (`AppUpdates`). It keeps the 3D files. |
| `:core:google` | Google login, the name, and the backup in the hidden app folder of the user's own Google Drive. With `:core:download` the only module that uses the network. `app.googleLogin` in `gradle.properties` shows or hides the login: `docs/google-login.md`. |
| `:third_party:exercise-player` | The copied 3D player. Never edited here. |
| `:feature:*` | One screen area each: `account` (first start, login, profile page, lock), `setup`, `exercises`, `plan` (the week, changing it, a day, templates), `workout` (the workout one set at a time, its timer service, choosing what to train, past workouts), `about` (settings, backup, credits and licences) and `update` (the update card) now, with `today` (the start screen and daily tracker), `progress` (the muscles, and the charts) and `diet` (charts, the meals of a week and of a day). A screen that shows a part of another feature gets it as a composable from `:app`, such as the meals on Today and Plan. |

Shared Gradle setup is in `build-logic`: `fitness.library`, `fitness.compose` and `fitness.feature`. A module's build file lists only what is special about it.

Rules:
- Features depend on `core`, never on each other. Navigation between them goes through `:app`.
- Each screen has one ViewModel with one immutable UI state. Composables only draw state and send events.
- Rules such as streaks, sets per muscle and plan edits live in `:core:model` as tested functions.

## New user data
Anything new that the user saves must also go in `Backup` and `BackupRepository`, with a default. Otherwise a restore loses it. The only exception is what belongs to one phone, such as the lock.

## No repeated code
- Search for an existing type, function or component before writing one. Extend it when it fits.
- When the same logic is needed in a second place, move it to the right `core` module in the same change.
- Weekly workouts and weekly meals share one week-schedule model, `WeekSchedule`: repeating weeks, per-week changes, and "this week" or "all future weeks" edits. Never write it twice.
- Colours, sizes and text styles come from `:core:ui`. Words on screen come from `strings.xml`. A name is used in one module only: the build checks it, because Android would silently keep one of two.
- Do not add an abstraction for something used once.

## Done means
Build, unit tests and lint pass, the change was seen working on a device or emulator, and the report says what was not checked.

## Never
- Commit signing keys, passwords or personal data.
- Send user data off the phone, except to the place that the user chose: their own file or their own Google Drive.
- Ship something new without its credit on the About screen and in `NOTICE.md`, and its licence text in `third_party/assets/licences/`.
- Use the TalktoFit name or logo, or MoveKit's videos and images.

## Skills
`add-feature`, `exercise-data`, `app-ui`, `plans-and-meals`, `release-app` in `.claude/skills/`.
