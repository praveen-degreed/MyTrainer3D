# Turn on the Google login

The code is ready. The login stays hidden until Google knows the app. Only the owner of the app can do steps 1 to 5. It is free.

Use the **personal** Google account that will also own the app on Google Play.

1. Open [Google Cloud](https://console.cloud.google.com/projectcreate) and make a project named `MyTrainer3D`.
2. Open [Google Drive API](https://console.cloud.google.com/apis/library/drive.googleapis.com) in that project and choose **Enable**.
3. Open [Branding](https://console.cloud.google.com/auth/branding). App name `MyTrainer3D`, your email address, audience **External**.
4. Open [Data access](https://console.cloud.google.com/auth/scopes) and add two scopes:
   - `https://www.googleapis.com/auth/userinfo.profile`
   - `https://www.googleapis.com/auth/drive.appdata`
5. Open [Clients](https://console.cloud.google.com/auth/clients) and make one client of the type **Android**:
   - Package name: `app.mytrainer3d`
   - SHA-1: `17:76:9F:D9:DA:E8:77:CE:AF:38:AC:F3:0B:7B:60:AA:0C:B1:1F:21`

   This is the public fingerprint of the release key. There is no secret to copy into the app. To test a debug build, make a second client with the SHA-1 of the debug key of that computer.

   If Google Play signs the app with another key, make a client for that SHA-1 too.
6. Under [Audience](https://console.cloud.google.com/auth/audience) the app starts in **Testing**: only the people you add there can log in, 100 at most, and their login ends after 7 days. Add yourself and test first. Then choose **Publish app**. Both scopes are non-sensitive, so the long review is not needed. Google checks the name and logo separately, and that check asks for a homepage on a domain you own.
7. Set `app.googleLogin=true` in `gradle.properties`, in a pull request with a new version.

## Test before the release
- Log in, allow the backup, and see the name.
- Change something, wait 10 seconds, and see "Last saved" in the profile.
- Clear the app, log in again, and load the backup.
- Log in without ticking the Drive box. The app must say that there is no backup.
- Log in on a phone with two Google accounts, close the app, open it, and see that the backup still saves.
- Use the app with no internet.
