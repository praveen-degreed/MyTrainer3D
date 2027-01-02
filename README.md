# MyTrainer3D

A free Android fitness app with 684 exercises in 3D, a weekly workout planner and a workout screen with timers. It works with no internet. No login needed, no ads, no tracking.

**[Website](https://praveen-degreed.github.io/MyTrainer3D/)** · **[Download for Android](https://github.com/praveen-degreed/MyTrainer3D/releases/latest)**

[![Watch the 50 second video](docs/site/pitch.webp)](https://praveen-degreed.github.io/MyTrainer3D/#video)

**[Watch the 50 second video](https://praveen-degreed.github.io/MyTrainer3D/#video)**

| Exercise in 3D | Wrong form | Your week | Change a day |
|---|---|---|---|
| ![Barbell squat in 3D](docs/site/screen-squat.webp) | ![Squat with the knees falling inward, marked in red](docs/site/screen-wrong.webp) | ![The training days of a week, each with the muscles in red](docs/site/screen-plan.webp) | ![One workout with sets and reps](docs/site/screen-day.webp) |

| Workout | Progress | Meals of the week | Meals of a day |
|---|---|---|---|
| ![One set with its weight and reps, and one button](docs/site/screen-workout.webp) | ![A body with the trained muscles in red, with example data](docs/site/screen-progress.webp) | ![A week of South Indian meals](docs/site/screen-meals.webp) | ![Four meals with portions](docs/site/screen-meal-day.webp) |

## What it does

**Exercises**
- 684 exercises in 3D, each on a male and a female body. Turn, zoom, pause or slow them down.
- Common mistakes for every exercise, with the problem marked in red.
- The muscles worked, and steps for almost all of them (673).
- Search, or browse by muscle, equipment, level or movement. Save the ones you like.

**Weekly planner**
- 12 ready-made plans: 4 beginner, 6 intermediate, 2 advanced.
- Add, swap, move and copy workouts, and set rest days.
- Swap an exercise for a similar, easier or harder one.
- Change one week, or that week and all future weeks.
- Save a week as your own template.

**Workout**
- One set at a time. The app fills in the next weight or reps from last time, and tells you why.
- Start the workout of the day, another one, or pick one exercise after the other.
- A rest timer starts after each set, and planks and cardio have their own. They also work when the phone is locked.
- Swap an exercise for today, or check its form in 3D.
- See a new best weight at once. Undo the last set when you tapped too early. An unfinished workout is kept when you close the app.
- Trained without the phone? Add a past workout, or tap the missed day in your plan.

**Today and progress**
- Today shows the workout of the day and one button. Your next meal, water, body weight, active minutes, sleep and a note are behind one line.
- A picture of the body with the muscles you trained in red, and which ones are rested.
- Weeks in a row with 3 or more workouts, a calendar, sets for each muscle group, best weights and body weight over time.

**Diet chart (optional)**
- South Indian meals for the whole week: vegetarian, vegetarian with egg, non-vegetarian or vegan.
- Swap any meal, mix in other food, type your own, or copy a day. Portions are in idli, cups and pieces. No calorie counting.

**Your profile**
- A greeting with your name, and your day in one look: workout, next meal, water, active minutes and weight.
- A male or female body in 3D, and every exercise in full screen.
- An optional lock with your fingerprint or the PIN of your phone.

**Backup**
- Automatic: choose a file in your Google Drive once, and the app saves to it after every change. No login in the app.
- Or save a file yourself when you want. Load either one on a new phone.

**Updates**
- When online, the app checks GitHub for a new version once a day. You decide whether to install it.

What was decided, and what may come later: see [docs/PLAN.md](docs/PLAN.md).

## Install

You need Android 12 or newer. The download is about 170 MB, because all the 3D files are inside.

1. On your phone, open the [latest release](https://github.com/praveen-degreed/MyTrainer3D/releases/latest) and tap the `.apk` file.
2. If Android asks, allow your browser to install apps.
3. Tap **Install**.

Later versions come inside the app. Version 0.1.0 cannot update itself: install the latest version over it once. Your saved exercises stay.

## Privacy

Your plan, meals, workouts, daily notes and saved exercises are stored on your phone. The app uses the internet only to check for an update and download it, and sends nothing about you. If you turn on automatic backup, your data is also in the file that you chose. Android's own backup may save a copy of your data to your Google account. Read the [privacy policy](https://praveen-degreed.github.io/MyTrainer3D/privacy.html).

## Build it

You need JDK 17 and Android SDK 37.

```bash
git clone https://github.com/praveen-degreed/MyTrainer3D.git
cd MyTrainer3D
./gradlew assembleFullDebug
```

| Command | What it does |
|---|---|
| `./gradlew assembleFullDebug` | The main app, with all 3D files inside |
| `./gradlew assembleSmallDebug` | A small app that downloads the 3D files once |
| `./gradlew bundlePlayRelease` | The file for Google Play: no updater of its own |
| `./gradlew test lint` | Tests and code checks |

Built with Kotlin and Jetpack Compose.

| Folder | What is in it |
|---|---|
| `app` | Start-up and navigation |
| `core` | Data, rules, shared design, 3D and downloads |
| `feature` | The screens, one module for each area |
| `third_party` | The 3D player and the licence texts |
| `3d` | The 3D files, as zip packs |
| `tools` | Scripts that make the exercise list and the 3D packs |
| `docs` | The website, the plan and the research |

Rules for the code are in [CLAUDE.md](CLAUDE.md).

## Credits

| Part | By | Licence |
|---|---|---|
| 3D player, movements, bodies, muscles and mistakes | [Mustafa Cihat Aykaş](https://github.com/cihataykas/talktofit-3d-exercises) | MIT |
| Gym machines | [devteamdrew](https://github.com/devteamdrew/gym3d) | MIT |
| Levels, equipment, movement types and steps | © [MoveKit](https://movekit.com), changed | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) |
| Barlow fonts | [The Barlow Project Authors](https://github.com/jpt/barlow) | SIL OFL 1.1 |

All credits and software libraries: [NOTICE.md](NOTICE.md).

MyTrainer3D is independent. It is not made, approved or sponsored by these projects, or by any other app with a similar name.

## Licence

This project's own code is under the [MIT licence](LICENSE). The parts listed under Credits keep their own licences.

## Train safely

The app gives general exercise information, not medical advice. No trainer has reviewed the ready-made plans. Ask a doctor first if you have an injury or a health condition. Stop if something hurts.
