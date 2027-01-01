# MyTrainer3D

A free, offline Android fitness app: 684 exercises in 3D. No login, ads or tracking.

**[Website and download](https://praveen-degreed.github.io/MyTrainer3D/)**

Plan: [docs/PLAN.md](docs/PLAN.md). Rules for the code: [CLAUDE.md](CLAUDE.md).

Build with JDK 17 and Android SDK 37: `./gradlew assembleFullDebug`. The full app has all 3D files inside and needs no internet. `assembleSmallDebug` makes a small app that downloads them once.

## Credits
- 3D player, movements and body models: [talktofit-3d-exercises](https://github.com/cihataykas/talktofit-3d-exercises) by Mustafa Cihat Aykaş, MIT.
- Gym machines: [gym3d](https://github.com/devteamdrew/gym3d) by devteamdrew, MIT.
- Exercise levels, equipment and steps: © [MoveKit](https://movekit.com), CC BY 4.0, changed.
- Fonts: Barlow, SIL Open Font License.

Full details: [NOTICE.md](NOTICE.md). MyTrainer3D is independent. It is not made or endorsed by these projects, or by any other app with a similar name.

The app gives general exercise information, not medical advice.
