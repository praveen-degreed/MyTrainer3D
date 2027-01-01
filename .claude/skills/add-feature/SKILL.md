---
name: add-feature
description: Adds or changes a feature in MyTrainer3D with clean modules and no repeated code. Use for any new screen, behaviour, refactor or bug fix in this project's Kotlin code.
---

# Add a feature

1. Read the matching row in `docs/PLAN.md`. If the request differs from it, ask, then update the plan.
2. Search for what already exists: types in `:core:model`, repositories in `:core:data`, components in `:core:ui`. Name what you will reuse before writing code.
3. Place each piece using the module table in `CLAUDE.md`:
   - a rule or calculation goes in `:core:model`, with a unit test written first;
   - loading or saving goes in a `:core:data` repository;
   - something drawn on two screens goes in `:core:ui`;
   - everything else stays in the feature module.
4. Write the ViewModel state, then the screen. Cover empty, loading, error and filled states.
5. Saved files (`jsonStore`) must stay readable: give every new field a default, never rename or remove one, and test that an old file still opens. Otherwise the user loses their history.
6. Check the diff for repeats: copied blocks, near-identical composables, literal colours, text outside `strings.xml`, an import from another feature.
7. Run `./gradlew test lint assembleFullDebug`, then use the feature on a device. Report what you ran and what you did not.

A bug fix starts with a test that fails because of the bug.
