# Features for a personal, offline Android fitness app

Research date: 1 January 2027. Sources are official pages, store listings, READMEs, guidelines and papers. Items marked **(inference)** are my judgement, not a source's claim. This is not medical advice.

## Summary

- The plan is strong on planning and exercise form. Its main gap is **logging speed and progression**: show last time's weight and reps beside each set, pre-fill them, and mark personal records.
- Other gaps: set types (warm-up, drop, failure), supersets, custom exercises, estimated one-rep max (1RM), swapping an exercise mid-workout, and weekly activity minutes.
- The muscle shares in the 3D data are a real advantage. Recent research counts indirect sets as part-sets, and the app already has the data to do that.
- Water tracking has the weakest case. A daily streak that breaks on rest days would also fit badly with planned rest.
- The rest timer is the hardest Android part. Build and test it early on the real phone.
- In 2027 Android starts checking developer identity for sideloaded apps worldwide. Installing by USB (ADB) stays exempt.

## Feature comparison

"Not stated" means the source I read does not mention it. It does not mean the app lacks it.

### Commercial apps

| Area | Hevy | Strong | JEFIT | Fitbod |
|---|---|---|---|---|
| Planning | Routine planner, calendar [[H1]](<https://play.google.com/store/apps/details?id=com.hevy&hl=en>) | Routines/templates [[S1]](<https://play.google.com/store/apps/details?id=io.strongapp.strong&hl=en>) | Full-week plans; a plan can hold up to 31 days [[J1]](<https://play.google.com/store/apps/details?id=je.fit&hl=en>)[[J2]](<https://www.jefit.com/features>) | Generates workouts from goals, equipment and past sessions [[F1]](<https://play.google.com/store/apps/details?id=com.fitbod.fitbod&hl=en>) |
| Logging | Previous values, warm-up/drop/failure sets, supersets [[H1]](<https://play.google.com/store/apps/details?id=com.hevy&hl=en>); RPE (effort score) [[H2]](<https://apps.apple.com/us/app/hevy-workout-tracker-gym-log/id1458862350>) | Same set types, supersets, notes [[S1]](<https://play.google.com/store/apps/details?id=io.strongapp.strong&hl=en>); RPE [[S2]](<https://help.strongapp.io/category/165-logging-a-workout>) | Set types, supersets, notes [[J2]](<https://www.jefit.com/features>) | Learns from past performance and your edits [[F1]](<https://play.google.com/store/apps/details?id=com.fitbod.fitbod&hl=en>) |
| Timers | Automatic rest timer [[H1]](<https://play.google.com/store/apps/details?id=com.hevy&hl=en>) | Automatic countdown [[S1]](<https://play.google.com/store/apps/details?id=io.strongapp.strong&hl=en>) | Rest and interval timers [[J2]](<https://www.jefit.com/features>) | Not stated in listing |
| Progress | Volume, best weight, reps, 1RM, muscle graphs [[H1]](<https://play.google.com/store/apps/details?id=com.hevy&hl=en>); streaks [[H2]](<https://apps.apple.com/us/app/hevy-workout-tracker-gym-log/id1458862350>) | Records, 1RM, volume graphs [[S1]](<https://play.google.com/store/apps/details?id=io.strongapp.strong&hl=en>) | 1RM, records, recovery chart, body map [[J2]](<https://www.jefit.com/features>) | Recovery and health tracking [[F1]](<https://play.google.com/store/apps/details?id=com.fitbod.fitbod&hl=en>) |
| Library | Hundreds of exercises with video; muscle and equipment filters; custom [[H1]](<https://play.google.com/store/apps/details?id=com.hevy&hl=en>) | Animated videos, instructions, custom [[S1]](<https://play.google.com/store/apps/details?id=io.strongapp.strong&hl=en>) | 1,400+ with video; movement patterns; custom [[J2]](<https://www.jefit.com/features>) | 1,000+ with video; muscle, equipment and keyword search [[F1]](<https://play.google.com/store/apps/details?id=com.fitbod.fitbod&hl=en>) |
| Body/daily | Weight, measurements, photos [[H2]](<https://apps.apple.com/us/app/hevy-workout-tracker-gym-log/id1458862350>) | Weight and measurements [[S1]](<https://play.google.com/store/apps/details?id=io.strongapp.strong&hl=en>) | Body measurements [[J1]](<https://play.google.com/store/apps/details?id=je.fit&hl=en>) | Weight-loss tracking [[F1]](<https://play.google.com/store/apps/details?id=com.fitbod.fitbod&hl=en>) |
| Free | Logging, no ads [[H1]](<https://play.google.com/store/apps/details?id=com.hevy&hl=en>)[[H2]](<https://apps.apple.com/us/app/hevy-workout-tracker-gym-log/id1458862350>) | Unlimited workouts, **3 routines** [[S3]](<https://apps.apple.com/us/app/strong-workout-tracker-gym-log/id464254577>) | Logging, rest timer, library, full history, 1RM, recovery; **2 own plans, 7 custom exercises** [[J2]](<https://www.jefit.com/features>) | Free trial, then subscription [[F2]](<https://apps.apple.com/us/app/fitbod-workout-gym-planner/id1041517543>) |
| Paid | Unlimited routines and custom exercises, complete history, trainer [[H2]](<https://apps.apple.com/us/app/hevy-workout-tracker-gym-log/id1458862350>) | Unlimited routines [[S3]](<https://apps.apple.com/us/app/strong-workout-tracker-gym-log/id464254577>); charts, measurements, plate and warm-up calculators [[S4, dated 2021]](<https://help.strongapp.io/article/132-strong-pro>) | Next-weight suggestions, adaptive plan, periodization, deeper analysis [[J2]](<https://www.jefit.com/features>) | All premium workouts and features [[F2]](<https://apps.apple.com/us/app/fitbod-workout-gym-planner/id1041517543>) |

### Open source apps

All are free to use. The release dates are the latest on GitHub when checked.

| App | Useful features | Maintained? |
|---|---|---|
| wger (AGPL-3.0) | Routines with automatic progression rules, body weight, measurements, photos, nutrition [[W1]](<https://github.com/wger-project/wger>). Keeps target and actual values for each set [[W2]](<https://wger.readthedocs.io/en/latest/api/routines.html>). Mobile app needs a backend [[W3]](<https://github.com/wger-project/flutter>) | 2.1.2, Oct 2026 [[W4]](<https://github.com/wger-project/flutter/releases>) |
| Flex (MIT) | Offline strength and cardio, plans, rest timer and alarms, graphs, no account [[X1]](<https://github.com/brandonp2412/Flex>)[[X2]](<https://f-droid.org/en/packages/com.presley.flexify/>) | 2.2.55, Dec 2026 [[X3]](<https://github.com/brandonp2412/Flex/releases>) |
| LiftApp (Kotlin/Compose) | Repeating plan with rest days, supersets, previous performance, measurements, 1RM, scheduled automatic backup [[L1]](<https://github.com/patrykandpatrick/liftapp>) | 0.12.0, Aug 2026 [[L2]](<https://github.com/patrykandpatrick/liftapp/releases>) |
| ForgeLog (GPL-3.0, Kotlin) | Closest match: no internet permission, previous sets, progression hints, lock-screen rest timer, records, JSON and CSV export [[G1]](<https://github.com/happyc0der/ForgeLog>) | 1.0, Sep 2026 [[G2]](<https://github.com/happyc0der/ForgeLog/releases>) |
| IronLog (Apache-2.0) | Swap for "session" or "session + plan", 3D muscle map, recovery, widget, backup [[I1]](<https://github.com/Yannam-Builds/Ironlog>) | Alpha, Jan 2027 [[I2]](<https://github.com/Yannam-Builds/Ironlog/releases>) |
| GetFit (MIT, Kotlin/Compose) | Previous values, records, volume, 7-day strip, weekly goal [[P1]](<https://github.com/warpirate/GetFitPro>) | 1.0.0, Jul 2026 [[P2]](<https://github.com/warpirate/GetFitPro/releases>) |

ForgeLog, IronLog and GetFit are small projects. Check each licence before reusing any code.

## How the current plan compares

**Common but missing:** previous values, set types, supersets, custom exercises, personal records and 1RM. These recur across [[H1]](<https://play.google.com/store/apps/details?id=com.hevy&hl=en>), [[S1]](<https://play.google.com/store/apps/details?id=io.strongapp.strong&hl=en>), [[J2]](<https://www.jefit.com/features>) and [[L1]](<https://github.com/patrykandpatrick/liftapp>). Progression help is paid in JEFIT [[J2]](<https://www.jefit.com/features>) but free in wger [[W2]](<https://wger.readthedocs.io/en/latest/api/routines.html>) and ForgeLog [[G1]](<https://github.com/happyc0der/ForgeLog>).

**Unusual but worth keeping:**
- **3D correct and wrong form.** The source project provides named mistakes for its exercises [[T1]](<https://github.com/cihataykas/talktofit-3d-exercises>). None of the sources above describe an equivalent.
- **"This week only" or "all future weeks".** I did not find this exact weekly choice. IronLog's "session" or "session + plan" swap is the nearest [[I1]](<https://github.com/Yannam-Builds/Ironlog>).

**Low value or needs changing:**
- **Water.** No compared source listed it. Official amounts also include water from food, so a glass count is only partial [[E9]](<https://www.efsa.europa.eu/en/press/news/nda100326>).
- **Daily streak.** Count weeks that met the plan instead, so rest days never break it **(inference)**.
- **Sleep entry.** Keep it optional. Health Connect could fill it later [[A1]](<https://developer.android.com/health-and-fitness/health-connect/data-types>).

## Recommended features

### Must have (version 1)

| Feature | Why | Source |
|---|---|---|
| Tick off sets, with last time's weight and reps shown and pre-filled | The biggest gap, and the base for progression | [[H1]](<https://play.google.com/store/apps/details?id=com.hevy&hl=en>)[[G1]](<https://github.com/happyc0der/ForgeLog>) |
| Autosave and resume an unfinished workout | Android may close the app mid-workout | [[G1]](<https://github.com/happyc0der/ForgeLog>) |
| Set types: warm-up, normal, drop, failure | Keeps warm-ups out of volume totals **(inference)** | [[H1]](<https://play.google.com/store/apps/details?id=com.hevy&hl=en>)[[S1]](<https://play.google.com/store/apps/details?id=io.strongapp.strong&hl=en>) |
| Weights, reps, time-only and bodyweight entry | Not every exercise uses kilograms | [[S1]](<https://play.google.com/store/apps/details?id=io.strongapp.strong&hl=en>)[[L1]](<https://github.com/patrykandpatrick/liftapp>) |
| Rest timer: automatic start, per-exercise time, works when locked | Standard feature and hard to add late | [[H1]](<https://play.google.com/store/apps/details?id=com.hevy&hl=en>)[[G1]](<https://github.com/happyc0der/ForgeLog>) |
| Weekly planner: repeat, this week/all future, move, copy, swap, rest days | Already planned. Repeating plans with rest days are proven | [[L1]](<https://github.com/patrykandpatrick/liftapp>) |
| Swap, skip or add an exercise today without changing the plan | Equipment is often busy **(inference)** | [[I1]](<https://github.com/Yannam-Builds/Ironlog>)[[G1]](<https://github.com/happyc0der/ForgeLog>) |
| Library: 3D form, steps, search, filters, favourites | The app's main strength | [[T1]](<https://github.com/cihataykas/talktofit-3d-exercises>)[[F1]](<https://play.google.com/store/apps/details?id=com.fitbod.fitbod&hl=en>) |
| Custom exercises | Covers equipment missing from the 684 | [[H1]](<https://play.google.com/store/apps/details?id=com.hevy&hl=en>)[[J2]](<https://www.jefit.com/features>) |
| Weekly sets per muscle, using muscle shares | Volume is the best-supported driver of muscle growth | [[E2]](<https://doi.org/10.1249/MSS.0000000000003897>)[[E3]](<https://doi.org/10.1007/s40279-025-02344-w>) |
| Records, estimated 1RM and a graph per exercise | Shows whether training is working | [[H1]](<https://play.google.com/store/apps/details?id=com.hevy&hl=en>)[[S1]](<https://play.google.com/store/apps/details?id=io.strongapp.strong&hl=en>) |
| Calendar and weekly consistency streak | Already planned; weekly avoids punishing rest | [[H2]](<https://apps.apple.com/us/app/hevy-workout-tracker-gym-log/id1458862350>) |
| Weekly activity minutes and strength days | Matches the two WHO adult targets | [[E1]](<https://doi.org/10.1136/bjsports-2020-102955>) |
| Body weight and note | Small and common | [[S1]](<https://play.google.com/store/apps/details?id=io.strongapp.strong&hl=en>)[[L1]](<https://github.com/patrykandpatrick/liftapp>) |
| Full export/import with a version number, plus backup reminder | The phone may hold the only copy | [[G1]](<https://github.com/happyc0der/ForgeLog>)[[A10]](<https://developer.android.com/identity/data/autobackup>) |

### Nice to have (later)

| Feature | Why | Source |
|---|---|---|
| "Try more weight or reps" hint | Simple rule: suggest it after every set reaches the top of its range | [[G1]](<https://github.com/happyc0der/ForgeLog>)[[E5]](<https://doi.org/10.7717/peerj.14142>) |
| Supersets | Common, but complicates timer and layout | [[H1]](<https://play.google.com/store/apps/details?id=com.hevy&hl=en>)[[L1]](<https://github.com/patrykandpatrick/liftapp>) |
| Effort score (RPE or reps in reserve) | Useful for progression; extra typing | [[S2]](<https://help.strongapp.io/category/165-logging-a-workout>)[[W2]](<https://wger.readthedocs.io/en/latest/api/routines.html>) |
| Plate and warm-up calculators | Handy for barbells; paid in Strong | [[S4]](<https://help.strongapp.io/article/132-strong-pro>) |
| Health Connect: read steps, sleep, weight | Removes typing, but adds permissions | [[A1]](<https://developer.android.com/health-and-fitness/health-connect/data-types>) |
| Scheduled automatic backup to a chosen folder | LiftApp already has scheduled backup | [[L1]](<https://github.com/patrykandpatrick/liftapp>)[[A9]](<https://developer.android.com/training/data-storage/shared/documents-files>) |
| Home-screen widget | Shows today's plan at a glance | [[I1]](<https://github.com/Yannam-Builds/Ironlog>)[[A8]](<https://developer.android.com/develop/ui/compose/glance>) |
| Body measurements and photos | Common; photos make backups large **(inference)** | [[H2]](<https://apps.apple.com/us/app/hevy-workout-tracker-gym-log/id1458862350>)[[W1]](<https://github.com/wger-project/wger>) |
| CSV export | Lets you use a spreadsheet | [[S1]](<https://play.google.com/store/apps/details?id=io.strongapp.strong&hl=en>)[[G1]](<https://github.com/happyc0der/ForgeLog>) |
| Sleep and water entry | Optional; hide if unused | [[E8]](<https://doi.org/10.5665/sleep.4716>)[[E9]](<https://www.efsa.europa.eu/en/press/news/nda100326>) |
| Live Update timer | Nicer countdown on Android 16+ | [[A7]](<https://developer.android.com/develop/ui/views/notifications/live-update>) |

### Skip

| Feature | Why | Source |
|---|---|---|
| Social feed, challenges, sharing | Needs other people and usually a server | [[H2]](<https://apps.apple.com/us/app/hevy-workout-tracker-gym-log/id1458862350>)[[J1]](<https://play.google.com/store/apps/details?id=je.fit&hl=en>) |
| AI-generated or adaptive plans | Complex; conflicts with a simple plan you control | [[F1]](<https://play.google.com/store/apps/details?id=com.fitbod.fitbod&hl=en>)[[J2]](<https://www.jefit.com/features>) |
| Muscle "recovery %" scores | Implies precision I could not verify | [[J2]](<https://www.jefit.com/features>) |
| Calories and food database | A separate product in size | [[W1]](<https://github.com/wger-project/wger>) |
| GPS routes | Needs location permission and long-running tracking | [[A5]](<https://developer.android.com/develop/background-work/services/fgs/service-types>) |
| Watch app | A second app to build | [[H1]](<https://play.google.com/store/apps/details?id=com.hevy&hl=en>)[[J2]](<https://www.jefit.com/features>) |
| Background health sync | Reading when the app opens is enough | [[A2]](<https://developer.android.com/health-and-fitness/health-connect/read-data>) |

## Health-evidence notes

Papers E1 to E7 were found through PubMed.

- **Activity:** WHO advises adults to do 150–300 minutes of moderate or 75–150 minutes of vigorous activity a week, or a mix. It adds muscle strengthening for all major muscle groups on 2+ days [[E1]](<https://doi.org/10.1136/bjsports-2020-102955>). *Design:* count one vigorous minute as two moderate minutes, which follows from those ranges **(inference)**.
- **Sets:** ACSM's 2026 position stand links 10+ weekly sets per muscle group with more growth. For strength it points to heavier loads (80%+ of 1RM), 2–3 sets, and 2+ sessions a week [[E2]](<https://doi.org/10.1249/MSS.0000000000003897>). It also reports that gains level off around 18–20 weekly sets [[E2]](<https://doi.org/10.1249/MSS.0000000000003897>). *Design:* show a guide line at 10, never a failure message below it.
- **Counting sets:** A review of 67 studies found the best fit when indirect sets count as half [[E3]](<https://doi.org/10.1007/s40279-025-02344-w>). Later work by the same group says the 0.5 value is not itself proven [[E4]](<https://doi.org/10.1007/s40279-026-02590-6>). *Design:* show direct and weighted sets separately. The project's muscle shares are rough, not measurements [[T1]](<https://github.com/cihataykas/talktofit-3d-exercises>).
- **Progression:** An 8-week trial found adding reps and adding load both workable [[E5]](<https://doi.org/10.7717/peerj.14142>). ACSM says progression is mainly needed for continued long-term gains [[E2]](<https://doi.org/10.1249/MSS.0000000000003897>). *Design:* hints should be optional.
- **Rest:** One review suggests a small growth benefit above 60 seconds and no clear extra benefit beyond 90 [[E6]](<https://doi.org/10.3389/fspor.2024.1429789>). ACSM found no effect of rest length on strength and too little data on growth [[E2]](<https://doi.org/10.1249/MSS.0000000000003897>). *Design:* default to 90 seconds, editable **(inference)**.
- **Training to failure and periodization:** Neither consistently changed results [[E2]](<https://doi.org/10.1249/MSS.0000000000003897>). They need not shape version 1.
- **Steps:** About 7,000 a day was linked with better outcomes than 2,000. This is an association [[E7]](<https://doi.org/10.1016/S2468-2667(25)00164-1>). *Design:* avoid a fixed 10,000 target.
- **Sleep:** The sleep societies recommend 7+ hours for adults [[E8, partly verified]](<https://doi.org/10.5665/sleep.4716>).
- **Water:** EFSA gives 2.0 L a day for women and 2.5 L for men [[E9]](<https://www.efsa.europa.eu/en/press/news/nda100326>). This includes food and drinks [[E9]](<https://www.efsa.europa.eu/en/press/news/nda100326>).

## Android notes

**Health Connect**
- Works on Android 9+. It is built into Android 14+; on Android 12–13 it is a separate Play Store app. It does not work in work profiles [[A3]](<https://developer.android.com/health-and-fitness/health-connect/availability>).
- Data sits in an on-device store [[A3]](<https://developer.android.com/health-and-fitness/health-connect/availability>), so reading needs no server of ours. I found no explicit offline statement.
- Each data type needs its own permission, which can be withdrawn at any time. The app must also have a privacy-policy screen [[A4]](<https://developer.android.com/health-and-fitness/health-connect/get-started>).
- By default, apps can read only 30 days before permission was first granted. Older data and background reading need extra permissions [[A2]](<https://developer.android.com/health-and-fitness/health-connect/read-data>).
- Android 14+ with SDK extension 20+ can count steps on the phone once an app has step permission [[A11]](<https://developer.android.com/health-and-fitness/health-connect/features/steps>).
- A Play Store release needs a health data declaration [[A12]](<https://developer.android.com/health-and-fitness/health-connect/publish>).

**Rest timer and reminders**
- Notifications need user permission on Android 13+ [[A13]](<https://developer.android.com/develop/ui/compose/notifications/notification-permission>).
- Exact alarms need special access. On Android 14+ it is off by default for new installs [[A6]](<https://developer.android.com/develop/background-work/services/alarms>).
- A listener-based exact alarm avoids that access [[A6]](<https://developer.android.com/develop/background-work/services/alarms>), but the app must keep running until it fires [[A14]](<https://developer.android.com/reference/android/app/AlarmManager>).
- When the phone is still and the screen is off, deep sleep (Doze) can delay normal exact alarms. The "allow while idle" kind fires at most once every nine minutes per app [[A15]](<https://developer.android.com/training/monitoring-device-state/doze-standby>). That is a poor fit for 90-second rests.
- For daily reminders, use inexact alarms. They need no special access, but may be late [[A6]](<https://developer.android.com/develop/background-work/services/alarms>).

**Foreground service**
- Apps targeting Android 12+ generally cannot start one from the background [[A16]](<https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start>). Apps targeting Android 14+ must declare a type and its permission [[A17]](<https://developer.android.com/develop/background-work/services/fgs/changes>).
- `shortService` lasts about three minutes. `health` suits exercise trackers but needs a qualifying permission, such as activity recognition. `specialUse` covers other cases and is reviewed by Google Play [[A5]](<https://developer.android.com/develop/background-work/services/fgs/service-types>).
- **Suggested design (inference):** start the service when the user taps "Start workout", save the timer's end time, and show a countdown notification. Test on the real phone while locked. ForgeLog takes a similar route and holds the processor awake during rest [[G1]](<https://github.com/happyc0der/ForgeLog>).
- Android's Live Updates guidance names starting a workout as a suitable use. Promotion checks exist on Android 16+ [[A7]](<https://developer.android.com/develop/ui/views/notifications/live-update>).

**Widget**
- Jetpack Glance builds widgets in Kotlin [[A8]](<https://developer.android.com/develop/ui/compose/glance>). Scheduled refresh cannot be more frequent than 30 minutes, so refresh when a set is saved [[A18]](<https://developer.android.com/develop/ui/views/appwidgets/advanced>).

**Backup and files**
- The system file picker can create and open backup files. It cannot overwrite an existing file through "create", so use dated names [[A9]](<https://developer.android.com/training/data-storage/shared/documents-files>).
- Android's own backup includes the database, but is limited to 25 MB and uses the user's Google Drive [[A10]](<https://developer.android.com/identity/data/autobackup>). **Decide on this deliberately:** it is on by default, which may conflict with "offline only".
- Turning it off may not stop phone-to-phone transfer on some Android 12+ devices [[A10]](<https://developer.android.com/identity/data/autobackup>).

**Installing the app**
- Developer verification expands worldwide in 2027 [[A19]](<https://developer.android.com/developer-verification>). ADB installs are exempt. A free limited account covers up to 50 devices, and an "advanced flow" allows unverified apps after a one-day wait [[A20]](<https://developer.android.com/developer-verification/guides/faq>).

**3D player**
- It needs Android 12 and OpenGL ES 3. The full project files take about 300 MB. Its speed has only been measured in an emulator [[T1]](<https://github.com/cihataykas/talktofit-3d-exercises>).

## Open questions

1. Which Android version and phone model will be used? This decides timer testing and step counting.
2. Should Google Drive backup be off, or is encrypted system backup acceptable?
3. Will installs use USB (ADB), or a file opened on the phone?
4. Gym, home or both? This decides whether plate calculators matter.
5. Should activity minutes be typed in, or estimated from workouts?
6. Ship all 684 exercises on both bodies, or one body to save space?

## Could not verify

- **Hevy's exact free limits.** Its help pages blocked automated reading. Search excerpts gave 4 routines, 7 custom exercises and limited history. Only the general Pro benefits are confirmed [[H2]](<https://apps.apple.com/us/app/hevy-workout-tracker-gym-log/id1458862350>).
- **Fitbod's rest timer and recovery percentages.** Its site also blocked reading; search excerpts mention both. Trial length is unconfirmed.
- **Strong's current paid list.** The detailed page is from 2021 [[S4]](<https://help.strongapp.io/article/132-strong-pro>). The three-routine limit comes from the iPhone listing, so Android may differ.
- **Hevy items cited to [[H2]](<https://apps.apple.com/us/app/hevy-workout-tracker-gym-log/id1458862350>), and Fitbod's pricing model [[F2]](<https://apps.apple.com/us/app/fitbod-workout-gym-planner/id1041517543>),** also come from iPhone listings.
- **The 7-hour sleep figure.** I saw it in a search excerpt of the official page; the page itself would not open.
- **wger's website feature page** was behind a bot check. I used its README and documentation.
- **EFSA's "includes food" detail** comes from a search excerpt of the scientific opinion. The press page confirms only the amounts.
- **None of the apps were installed or tested.**

## Sources

**Apps**
- [H1] Hevy, Google Play: https://play.google.com/store/apps/details?id=com.hevy&hl=en
- [H2] Hevy, App Store: https://apps.apple.com/us/app/hevy-workout-tracker-gym-log/id1458862350
- [S1] Strong, Google Play: https://play.google.com/store/apps/details?id=io.strongapp.strong&hl=en
- [S2] Strong logging help: https://help.strongapp.io/category/165-logging-a-workout
- [S3] Strong, App Store: https://apps.apple.com/us/app/strong-workout-tracker-gym-log/id464254577
- [S4] Strong PRO help: https://help.strongapp.io/article/132-strong-pro
- [J1] JEFIT, Google Play: https://play.google.com/store/apps/details?id=je.fit&hl=en
- [J2] JEFIT features and pricing: https://www.jefit.com/features
- [F1] Fitbod, Google Play: https://play.google.com/store/apps/details?id=com.fitbod.fitbod&hl=en
- [F2] Fitbod, App Store: https://apps.apple.com/us/app/fitbod-workout-gym-planner/id1041517543
- [W1] wger README: https://github.com/wger-project/wger
- [W2] wger routines: https://wger.readthedocs.io/en/latest/api/routines.html
- [W3] wger mobile README: https://github.com/wger-project/flutter
- [W4] wger mobile releases: https://github.com/wger-project/flutter/releases
- [X1] Flex README: https://github.com/brandonp2412/Flex
- [X2] Flex, F-Droid: https://f-droid.org/en/packages/com.presley.flexify/
- [X3] Flex releases: https://github.com/brandonp2412/Flex/releases
- [L1] LiftApp README: https://github.com/patrykandpatrick/liftapp
- [L2] LiftApp releases: https://github.com/patrykandpatrick/liftapp/releases
- [G1] ForgeLog README: https://github.com/happyc0der/ForgeLog
- [G2] ForgeLog releases: https://github.com/happyc0der/ForgeLog/releases
- [I1] IronLog README: https://github.com/Yannam-Builds/Ironlog
- [I2] IronLog releases: https://github.com/Yannam-Builds/Ironlog/releases
- [P1] GetFit README: https://github.com/warpirate/GetFitPro
- [P2] GetFit releases: https://github.com/warpirate/GetFitPro/releases
- [T1] TalktoFit 3D Exercises README: https://github.com/cihataykas/talktofit-3d-exercises

**Health**
- [E1] WHO 2020 guidelines: https://doi.org/10.1136/bjsports-2020-102955
- [E2] ACSM 2026 position stand: https://doi.org/10.1249/MSS.0000000000003897
- [E3] Pelland et al., weekly volume: https://doi.org/10.1007/s40279-025-02344-w
- [E4] Remmert et al., per-session volume: https://doi.org/10.1007/s40279-026-02590-6
- [E5] Plotkin et al., load or reps: https://doi.org/10.7717/peerj.14142
- [E6] Singer et al., rest: https://doi.org/10.3389/fspor.2024.1429789
- [E7] Ding et al., steps: https://doi.org/10.1016/S2468-2667(25)00164-1
- [E8] AASM/SRS sleep statement: https://doi.org/10.5665/sleep.4716 and https://aasm.org/seven-or-more-hours-of-sleep-per-night-a-health-necessity-for-adults/
- [E9] EFSA water values: https://www.efsa.europa.eu/en/press/news/nda100326 and https://efsa.onlinelibrary.wiley.com/doi/10.2903/j.efsa.2010.1459

**Android**
- [A1] Health data types: https://developer.android.com/health-and-fitness/health-connect/data-types
- [A2] Reading health data: https://developer.android.com/health-and-fitness/health-connect/read-data
- [A3] Availability: https://developer.android.com/health-and-fitness/health-connect/availability
- [A4] Getting started: https://developer.android.com/health-and-fitness/health-connect/get-started
- [A5] Foreground service types: https://developer.android.com/develop/background-work/services/fgs/service-types
- [A6] Alarms: https://developer.android.com/develop/background-work/services/alarms
- [A7] Live Updates: https://developer.android.com/develop/ui/views/notifications/live-update
- [A8] Glance: https://developer.android.com/develop/ui/compose/glance
- [A9] File picker: https://developer.android.com/training/data-storage/shared/documents-files
- [A10] Auto Backup: https://developer.android.com/identity/data/autobackup
- [A11] Steps: https://developer.android.com/health-and-fitness/health-connect/features/steps
- [A12] Publishing: https://developer.android.com/health-and-fitness/health-connect/publish
- [A13] Notification permission: https://developer.android.com/develop/ui/compose/notifications/notification-permission
- [A14] AlarmManager: https://developer.android.com/reference/android/app/AlarmManager
- [A15] Doze: https://developer.android.com/training/monitoring-device-state/doze-standby
- [A16] Background start limits: https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
- [A17] Foreground service changes: https://developer.android.com/develop/background-work/services/fgs/changes
- [A18] Widget updates: https://developer.android.com/develop/ui/views/appwidgets/advanced
- [A19] Developer verification: https://developer.android.com/developer-verification
- [A20] Verification FAQ: https://developer.android.com/developer-verification/guides/faq
