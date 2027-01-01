---
name: plans-and-meals
description: Creates or edits workout templates and South Indian diet charts. Use when adding, changing or checking ready-made plans, exercises inside them, dishes or portions.
---

# Plans and meals

Templates and charts are data files, not code. Workout templates are in `core/data/src/main/assets/templates.json`, and `BundledTemplatesTest` checks them. Both use `WeekSchedule`.

## Workout templates
- Start from `docs/research/workout-plans.md`, which has 9 plans and their sources. The other 3 are in `docs/research/gym-chart.md` and `docs/research/extra-templates.md`.
- Every exercise id must exist. Beginner plans avoid exercises rated advanced.
- Include level, days, place, sets, rep range, rest, and cardio minutes.
- Recount weekly sets per muscle after a change. Fix clear gaps, such as no hamstrings or far more pushing than pulling.
- Write our own plans. Do not copy a named program.

## Diet charts
Dishes and charts are in `core/data/src/main/assets/food.json`, and `BundledFoodTest` checks them. Never rename or remove a dish `id`: saved meals use it.
- Four types: vegetarian, vegetarian with egg, non-vegetarian, vegan. Four slots: breakfast, lunch, evening snack, dinner.
- Use real South Indian dishes. Tag each with type, slot and region: Tamil Nadu, Kerala, Karnataka, Andhra and Telangana, or all.
- Check every ingredient against the type. Ghee, curd, buttermilk and paneer are not vegan.
- Give household portions, such as "3 idli, 1 cup sambar".
- No calorie targets or eating streaks. Show protein only when its source allows use in an app.
- Keep the health note: people under 18, pregnant or breastfeeding, with diabetes or kidney disease, or with a past eating disorder should ask a professional first.

These are general samples. Never describe them as medical or personal advice.
