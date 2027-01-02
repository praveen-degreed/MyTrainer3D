# Publishing on Google Play

Google's rules were read on 1 January 2027. Check them again in Play Console.

## Before you pay
1. **Use a personal Google account**, not a work account. The owner of the account owns the app.
2. **Ask Play support if a fitness app may use a personal account.** Google asks for an organization account for "health apps, such as medical apps". It files fitness under "health and fitness" and gives no clear answer. [Account types](https://support.google.com/googleplay/android-developer/answer/10788890)
3. Know what is public: your legal name, country and developer email.

## Steps
1. Open a developer account: US$25 once, an identity document, and a check with a real Android phone.
2. Create the app with the texts in `listing.md`.
3. **Set the signing key before the first upload.** In Play App Signing choose to use your own key, and follow Google's steps with `mytrainer3d-release.jks`, alias `mytrainer3d`. Google's own key is the default. With it, people could not move between the GitHub app and the Play app without losing their data. It cannot be changed after open testing or production starts. [Play App Signing](https://support.google.com/googleplay/android-developer/answer/9842756)
4. Get the `.aab` file: on GitHub open Actions, the run of the newest tag, then the artifact `google-play`. It is kept for 90 days.
5. Upload it to **closed testing**. A new personal account needs 12 testers who stay opted in for 14 days without a break. [Testing rule](https://support.google.com/googleplay/android-developer/answer/14151465)
6. Fill in the forms below.
7. After 14 days ask for production access. Google usually answers within 7 days.

Keep the key and its password out of chats, emails and this repository.

## Forms
| Form | Answer |
|---|---|
| Data safety | Collects no data. Shares no data. What stays on the phone does not count as collected. Automatic backup is off until the user turns it on or logs in with Google, and goes to their own Google Drive or file, never to us. Read Google's questions once more with this in mind before you send the form. |
| Ads | No |
| App access | Everything opens without a login. Google login is optional |
| Target audience | 18 and over |
| Health apps | Activity and fitness, and nutrition and weight management |
| Foreground service | Type "special use". It is the countdown that the user starts in a workout: it shows the time left and buzzes when the phone is locked. If it is stopped, the user misses the end of the rest. Google asks for a short video: start a workout, tap Set done, lock the phone, and show the notification. |
| Content rating | Answer the questions: no violence, no sex, no gambling, no contact between users |

## Later
- **From April 2027** Google asks for three foldable screenshots and its "Tier 3" quality for large screens. Check this before that month. [Announcement](https://developer.android.com/blog/posts/google-play-adaptive-quality-standards)
- **From August 2027** new versions must target Android API 37.
- **Apps from GitHub too:** during 2027 Google wants a verified developer for apps installed outside Play. The same account covers both when the app is registered in it. [Developer verification](https://developer.android.com/developer-verification/guides/google-play-console)
