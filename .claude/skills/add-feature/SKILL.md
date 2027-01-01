---
name: add-feature
description: Adds or changes a feature in the exercise app with clean modules and no repeated code. Use for any new screen, behaviour, refactor or bug fix in this project's Kotlin code.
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
5. If the database changes, add a Room migration and a test for it. Never use destructive migration: it deletes the user's history.
6. Check the diff for repeats: copied blocks, near-identical composables, literal colours, text outside `strings.xml`, an import from another feature.
7. Run `./gradlew test lint assembleFullDebug`, then use the feature on a device. Report what you ran and what you did not.

A bug fix starts with a test that fails because of the bug.
