---
name: release-app
description: Prepares a GitHub release and the in-app update. Use when changing the version, signing, release files or the update feature.
---

# Release

Publish only when the user asks for that release.

1. Check that `app.packsUrl` is set and that every file in `packs.json` opens from that address. The small version needs this. Build both `assembleFullRelease` and `assembleSmallRelease`, and update each installed version with its own kind.
2. Run tests and lint. Install the new build over the previous version and confirm that history and plans are still there.
3. Increase `versionCode` and set `versionName`.
4. Build the signed release APK. Use the same signing key every time: Android refuses an update signed with another key. The key and its passwords stay outside the repository, with a backup the user controls.
5. Check the licences page against the `exercise-data` skill.
6. Show the user the version, notes and files. After their yes, create the GitHub release with the APK and its SHA-256.

## In-app update
- Check GitHub's latest release at most once a day, and when the user taps "Check for updates". Offline is normal, so never show it as an error.
- Send no user data with the request.
- Show the version, notes and size, and let the user choose. Never download without asking.
- Verify the SHA-256 and that the APK has our package name and signing certificate before opening Android's installer. The user confirms the install there.
- Suggest a backup first.
