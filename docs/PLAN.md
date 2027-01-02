# Plan

## Agreed
| Part | What it does |
|---|---|
| Exercises | 684 in 3D, male and female, correct and wrong form. Group by muscle, equipment, level, movement or saved. |
| 3D files | In `3d/` of this same repository, as 10 zip packs. The main app, **full**, has them inside (170 MB) and never needs internet. The optional **small** app (9 MB) downloads them once, when the user taps; a dropped connection is tried again, and a stopped download continues. |
| Workout templates | 12 plans: 4 beginner, 6 intermediate (one is the chart from `docs/research/gym-chart.md`), 2 advanced. Originals never change. Users can save their own. |
| Main plan | 5 mixed days, core on 3 days, 20 min cardio after each workout. |
| Weekly planner | Add, swap, move, copy, rest day. Change one week or all future weeks. Finished workouts stay as they were. |
| Levels | Filter when adding. Easier and harder swaps. Nothing is locked. |
| Workout | One set at a time, the next weight or reps with a reason, new best at once, rest timer, cardio timer. From the plan, another workout, or one exercise after the other. A past workout can be added. |
| Simple screens | One question and one main button on a screen. Everything else is one tap away. |
| Diet chart | Optional. South Indian meals: vegetarian, vegetarian with egg, non-vegetarian, vegan. Any dish can be mixed in, or typed. |
| Tracking | Body weight, active minutes, note, streak, best weight, sets per muscle. Water and sleep optional. |
| Backup | To the user's own Google Drive after an optional Google login, or to a file. |
| Profile | Greeting, today in one look, next meal, plans, name and 3D body. Optional lock with the finger or the PIN of the phone. |
| Updates | The app checks GitHub Releases and the user confirms the install. |
| Language | English only. |

Not planned: accounts of our own, social, ads, calorie counting, AI coaching, GPS, watch app.

Meals show portions. Protein is optional and comes later: it needs Indian food data with a licence that allows use in an app.

## Build order
1. Exercise list with search, grouping and live 3D. **Done 1 January 2027.**
2. Weekly planner and templates. **Done 1 January 2027.** Weights are not planned: the workout screen remembers the last ones.
3. Workout screen, timers and history. **Done 1 January 2027.** Supersets and set types are not in it.
4. Today and progress. **Done 1 January 2027.** The row of weeks counts weeks with 3 or more workout days, so rest days never break it.
5. Diet chart. **Done 1 January 2027.** 74 dishes and 4 charts in `food.json`. Off until the user picks a chart. Ticks are kept in the diary, with no streaks or totals.
6. Backup. **Done 1 January 2027.** One file with everything except the workout that is going on. The user picks the place in Android's own file screen, such as Google Drive, so the app needs no login. Loading replaces what is on the phone. Since 0.7.0 the app can also save by itself: the user chooses the file once, and `AutoBackup` writes to it after each change. Drive does not let an app use a whole folder, so it is one file. (Done early: in-app update, settings, credits and the landing page.)
7. Profile, full-screen 3D, Google login and lock. **Built 1 January 2027, for 0.9.0.** Google gives the name only: the gender needs a special permission with a review, so the user taps male or female. The login is hidden until the app is registered at Google: `docs/google-login.md`.
8. Simpler screens. **Built 2 January 2027, for 0.10.0.** One set at a time, next weight with a reason, free workouts, the muscle picture and past workouts. The rule for the next weight: first more reps, up to the top of the goal, and then a little more weight. After missed reps the same weight comes again. Ideas came from looking at other apps, but all code and drawings are our own.

## Later
- Publish on Google Play. The app, listing and privacy policy are ready since 1 January 2027. The account, the closed test and the forms are for the owner: `docs/play/README.md`.

## Still to decide
- The repository may move to another owner. Do it before sharing the app, then change `app.packsUrl` and `app.releasesUrl` in `gradle.properties`: installed apps keep the old address.
- Name: MyTrainer3D, `app.mytrainer3d`, chosen 1 January 2027. Other apps are called MyTrainer. A web search found no active trademark, but the official registers were not searched.
- The 11 exercises with no level, equipment or steps yet.

## Sources
Research is in `docs/research/`. The South Indian meals are our own samples and replace the sample charts in `diet-chart.md`. No trainer or dietitian has reviewed the plans or meals.
