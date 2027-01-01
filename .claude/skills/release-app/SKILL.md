---
name: release-app
description: Prepares a GitHub release and the in-app update. Use when changing the version, signing, release files or the update feature.
---

# Release

Publish only when the user asks for that release.

1. Check that `app.packsUrl` is set and that every file in `packs.json` opens from that address. The small version needs this. Build both `assembleFullRelease` and `assembleSmallRelease`, and update each installed version with its own kind.
2. Run tests and lint. Install the new build over the previous version and confirm that history and plans are still there.
3. Increase `app.versionCode` and set `app.versionName` in `gradle.properties`. Write the changes in `docs/releases/<version>.md`.
4. Merge the pull request. Then the user tags `main` with `v<version>`, and GitHub builds, signs and releases it (`.github/workflows/release.yml`, `.github/sign.sh`). Use the same signing key every time: Android refuses an update signed with another key, also over a debug build. The key stays outside the repository, with a backup the user controls, and in the secrets `SIGNING_KEY` and `SIGNING_PASSWORD`.
   The same run keeps the signed file for Google Play as the artifact `google-play`. The user uploads it: `docs/play/README.md`. The Play version must never get an updater, `INTERNET` or `REQUEST_INSTALL_PACKAGES`.
5. Check the licences page against the `exercise-data` skill.
6. Show the user the version and notes before the tag. Installed apps find the release only when:
   - it is a normal release, not a draft or prerelease, with the tag `v<version>`
   - the files are named `MyTrainer3D-<version>.apk` (full) and `MyTrainer3D-<version>-small.apk`
   - the changes are lines that start with `- `. The app shows the first five.

## In-app update
- Check GitHub's latest release at most once a day, and when the user taps "Check for updates". Offline is normal, so never show it as an error.
- Send no user data with the request.
- Show the version, notes and size, and let the user choose. Never download without asking.
- The app checks the SHA-256 that GitHub gives. Android checks the package name and the signing key.
