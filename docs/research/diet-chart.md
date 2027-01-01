# A diet chart for a personal, offline Android fitness app

Research date: 1 January 2027. This is general information, not medical advice. **(Proposal)** marks my design ideas. **(Inference)** marks my judgement. **(Extract only)** means I saw the source through a search extract, not the full page. Research papers were found through PubMed; I read their abstracts, and each links to its DOI.

## Summary

- **Build a weekly meal planner first (proposal).** Each day has meal slots, normal foods, household portions, a swap list and an optional tick. It copies and edits like the workout planner. No food database is needed.
- **Add an optional protein estimate second.** Protein has the strongest evidence for people who lift, but the gains are small and level off at about 1.6 g per kg of body weight a day.
- **Leave full calorie counting out.** It costs the most work, needs a large food database, and diet-app use is linked with disordered eating. That link is not proven to be cause and effect.
- **Best free offline food data: USDA FoodData Central.** It is public domain (CC0), so bundling and commercial use are allowed.
- **Do not give everyone the same target.** Age, pregnancy, illness, eating disorder history, weight and goal all matter, and all are unknown here.

## 1. How diet charts are built

Official guides mostly set **food groups and proportions**, not fixed menus.

| Source | Structure |
|---|---|
| WHO (January 2026) | At least 400 g fruit and vegetables and 25 g fibre a day. Free sugars under 10% of energy, salt under 5 g, protein 10–15% of energy [[WHO]](https://www.who.int/news-room/fact-sheets/detail/healthy-diet) |
| UK Eatwell | Just over a third fruit and vegetables, just over a third starchy food, then protein foods and dairy. Balance can be reached over a day or a week, not every meal [[NHS]](https://www.nhs.uk/live-well/eat-well/food-guidelines-and-food-labels/the-eatwell-guide/) |
| US 2025–2030 | Protein at every meal, 1.2–1.6 g/kg a day [[DGA]](https://www.realfood.gov/documents/DGA.pdf). At 2,000 kcal: 3–4 protein, 3 dairy, 3 vegetable, 2 fruit and 2–4 whole grain servings [[Servings table]](https://www.realfood.gov/documents/Daily%20Serving%20Sizes.pdf) |
| India ICMR-NIN, 2,000 kcal | Raw weights: cereals 250 g, pulses 85 g, milk or curd 300 ml, vegetables 400 g, fruit 100 g, nuts and seeds 35 g, oils 27 g. Egg, fish or meat can replace some pulses [[NIN brief]](https://www.nin.res.in/brief/Policy%20Brief%20My%20Plate%20J18%2024.pdf) |
| Canada | Half the plate vegetables and fruit, a quarter whole grains, a quarter protein foods. It is a guide to proportion, not amount [[Health Canada]](https://www.canada.ca/en/health-canada/services/food-guide/eating-support/cooking/make-healthy-meals-plate.html) |
| US DASH plan | A ready seven-day chart: breakfast, lunch, dinner and snacks at 2,000 kcal [[NHLBI]](https://www.nhlbi.nih.gov/resources/week-dash-eating-plan). It says not to worry if some days miss the target; the average of several days matters [[PDF]](https://www.nhlbi.nih.gov/sites/default/files/publications/WeekOnDASH.pdf) |

**These sources disagree on protein.** WHO's range is about 50–75 g a day at 2,000 kcal [[WHO]](https://www.who.int/news-room/fact-sheets/detail/healthy-diet). The US figure depends on body weight and can be higher. The NIN brief is also inconsistent: its table says 400 g vegetables and 100 g fruit, while its text says 350 g and 150 g [[NIN brief]](https://www.nin.res.in/brief/Policy%20Brief%20My%20Plate%20J18%2024.pdf).

**Portions.** The British Dietetic Association (BDA) uses easy measures: 90 g cooked meat is a deck of cards, 140 g fish is the palm of a hand, 150 g beans is four tablespoons, and 30 g nuts is a handful [[BDA]](https://www.bda.uk.com/resource/food-facts-portion-sizes.html).

**Training and rest days.** The BDA says to have protein and carbohydrate at every meal and to match carbohydrate to training load. It gives no specific rest-day rule [[BDA sport]](https://www.bda.uk.com/resource/sport-exercise-nutrition.html). One chart for both days, plus an optional extra starchy portion on hard days, is enough **(proposal)**.

**Gyms:** I found no authoritative gym standard for diet charts, so I make no claim about what gyms usually give.

## 2. What the evidence says

| Topic | Finding | Strength |
|---|---|---|
| Daily protein | Across 49 trials, extra protein added about 0.30 kg of fat-free mass. There was no further gain above about 1.6 g/kg a day [[Morton 2018]](https://doi.org/10.1136/bjsports-2017-097608). A review of 74 trials also found small gains [[Nunes 2022]](https://doi.org/10.1002/jcsm.12922) | **Strong** for a small effect. Nunes rates lean mass evidence moderate and strength evidence low |
| Expert ranges | ISSN: 1.4–2.0 g/kg [[ISSN]](https://doi.org/10.1186/s12970-017-0177-8). Dietitians and ACSM: 1.2–2.0 g/kg [[Joint paper, 2016]](https://www.dietitians.ca/DietitiansOfCanada/media/Documents/Resources/noap-position-paper.pdf) | Expert consensus |
| Plant protein | In 38 untrained young men eating 1.6 g/kg, vegans and meat eaters gained similarly over 12 weeks. Both groups used protein supplements [[Hevia-Larraín 2021]](https://doi.org/10.1007/s40279-021-01434-9) | Limited: one small study |
| Protein timing | After adjusting for other factors, timing around training made no significant difference. Total protein mattered most [[Schoenfeld 2013]](https://doi.org/10.1186/1550-2783-10-53) | **Weak** case for a strict "window" |
| Spreading protein | ISSN suggests 20–40 g every 3–4 hours [[ISSN]](https://doi.org/10.1186/s12970-017-0177-8) | Reasonable default, not a rule |
| Carbohydrate | Unlikely to change lifting performance when fed, at up to 10 sets per muscle group [[Henselmans 2022]](https://doi.org/10.3390/nu14040856). BDA: 3–5 g/kg for general fitness [[BDA sport]](https://www.bda.uk.com/resource/sport-exercise-nutrition.html) | Moderate; longer sessions differ |
| Energy for muscle gain | The ideal surplus is unknown [[Slater 2019]](https://doi.org/10.3389/fnut.2019.00131). One review suggests gaining 0.25–0.5% of body weight a week [[Iraki 2019]](https://doi.org/10.3390/sports7070154) | **Weak**: narrative reviews |
| Losing weight | CDC: about 1–2 lb a week [[CDC]](https://www.cdc.gov/healthy-weight-growth/losing-weight/index.html). In 24 athletes, a slower loss (about 0.7% a week) kept or built more lean mass than a faster one [[Garthe 2011]](https://doi.org/10.1123/ijsnem.21.2.97) | Official advice; one small trial |
| Fluids | UK: 6–8 cups or glasses a day [[NHS]](https://www.nhs.uk/live-well/eat-well/food-guidelines-and-food-labels/the-eatwell-guide/). EFSA: 2.0 L (women) and 2.5 L (men), **including water in food** [[EFSA, extract only]](https://efsa.europa.eu/de/efsajournal/pub/1459) | Official guidance; needs rise with heat and exercise |

### Who should not follow generic targets

- **Under 18 or pregnant.** An NHS weight-loss guide says it is for healthy adults with a BMI of 25 or more, not for children or pregnant women [[NHS guide]](https://assets.nhs.uk/tools/download-panels/data/weight-loss/pdf/all-weeks.pdf). The NHS advises people with obesity not to try to lose weight in pregnancy [[NHS]](https://www.nhs.uk/pregnancy/related-conditions/existing-health-conditions/overweight/). Breastfeeding raises energy and nutrient needs [[DGA]](https://www.realfood.gov/documents/DGA.pdf).
- **Kidney disease.** Some people need moderate protein, and too little is also harmful. A dietitian should set the balance [[NIDDK]](https://www.niddk.nih.gov/health-information/kidney-disease/chronic-kidney-disease-ckd/healthy-eating-adults-chronic-kidney-disease).
- **Diabetes.** Regular meals help avoid high and low blood sugar. Carbohydrate targets should come from a doctor or dietitian [[CDC]](https://www.cdc.gov/diabetes/healthy-eating/diabetes-meal-planning.html).
- **Eating disorder now or in the past, a medical condition, or a special diet.** Talk to a health professional first [[NHS]](https://www.nhs.uk/better-health/lose-weight/calorie-counting/).

## 3. What other apps do

| App | Approach | Server or database? |
|---|---|---|
| MyFitnessPal | Calorie and macro log with 20.5M+ foods. Barcode logging is listed under Premium; full meal planning is Premium+ [[App Store]](https://apps.apple.com/us/app/myfitnesspal-calorie-counter/id341232718) | Needs a very large database |
| Cronometer | 1.1M+ foods and 95+ vitamins and minerals; free barcode scanning [[App Store]](https://apps.apple.com/us/app/cronometer-calorie-counter/id1145935738). The calorie summary can be hidden [[Help, extract only]](https://support.cronometer.com/hc/en-us/articles/360060616191-Energy-Summary) | Staff said in old forum posts that size and licences prevented offline use [[Forum, extract only]](https://forums.cronometer.com/discussion/2405/strategy-for-offline-use) |
| OpenNutriTracker (GPLv3) | No account; encrypted local diary; recipes; JSON/CSV export. It promises no "streak guilt", yet still shows a day streak [[README]](https://github.com/simonoppowa/OpenNutriTracker) | Food search goes to Open Food Facts and its own backend |
| Waistline (GPLv3) | Local foods, meals and recipes. Internet is used only for barcode, online search and upload [[README]](https://github.com/davidhealey/waistline) | Works with foods you type in yourself |
| wger (AGPL-3.0) | Plans contain named meals [[code]](https://github.com/wger-project/wger/blob/master/wger/nutrition/models/meal.py). Eaten items are logged separately and can link to a planned meal [[code]](https://github.com/wger-project/wger/blob/master/wger/nutrition/models/log.py) | Uses Open Food Facts data [[README]](https://github.com/wger-project/wger); the mobile app needs a backend [[README]](https://github.com/wger-project/flutter) |

**Lesson (inference):** planning, copying, swapping and ticking need no server. Barcode scanning and branded foods are what create the database problem. wger's split between *planned* and *eaten* is worth copying as an idea, not as code, because of its licence.

## 4. Free food data

| Data | Licence | Download size | Bundle / commercial use? |
|---|---|---|---|
| **USDA FoodData Central** | Public domain, CC0 1.0; credit is requested [[USDA]](https://fdc.nal.usda.gov/api-guide/) | Foundation Foods JSON 681 KB zipped, 9 MB open. SR Legacy CSV 6.7 MB zipped, 54 MB open. Full set 463 MB zipped [[USDA]](https://fdc.nal.usda.gov/download-datasets/) | **Yes / yes.** Best choice |
| UK CoFID | Open Government Licence v3.0; Excel, 4.42 MB [[GOV.UK]](https://www.gov.uk/government/publications/composition-of-foods-integrated-dataset-cofid) | 4.42 MB | Yes / yes, with credit [[OGL, extract only]](https://www.nationalarchives.gov.uk/doc/open-government-licence/version/3/) |
| German BLS 4.0 | CC BY 4.0; credit the Max Rubner-Institut [[BLS]](https://blsdb.de/download). 7,140 foods [[BLS]](https://blsdb.de/) | Not stated | Yes / yes, with credit |
| French Ciqual | 2020 version: Licence Ouverte; the page says a newer version replaces it [[data.gouv.fr]](https://www.data.gouv.fr/datasets/5369a15fa3a729239d2065b7/) | 3.5 MB Excel (2020) | Open licence, but 2025 terms not verified |
| Open Food Facts | Database ODbL, contents DbCL, images CC BY-SA [[OFF]](https://world.openfoodfacts.org/data) | CSV about 0.9 GB zipped, 9 GB open [[OFF]](https://world.openfoodfacts.org/data) | Yes / yes [[Terms]](https://world.openfoodfacts.org/terms-of-use), **but** a public adapted database must also be ODbL [[ODbL]](https://opendatacommons.org/licenses/odbl/summary/). Accuracy is not guaranteed |
| Indian IFCT 2017 | NIN copyright. Storing it electronically to make a product needs written permission [[IFCT, extract only]](https://www.nin.res.in/ebooks/IFCT2017.pdf) | Over 10 MB PDF | **No**, not without permission |

**Meal plans.** NHLBI says its website content is public domain unless noted. It asks that publications not be changed or used for endorsement [[NHLBI]](https://www.nhlbi.nih.gov/about/contact/trademark-branding-and-logo). The DASH week is therefore reusable, but **link to it** rather than edit it. Original charts are cleaner **(proposal)**.

## 5. Design recommendation (proposal)

| Option | Effort | Value | Risk |
|---|---|---|---|
| **(a) Planner, portions, tick-off** | Low: reuses the workout planner pattern | High for routine and shopping | Low |
| (b) Protein only | Medium: about 100 foods from USDA | Useful for lifters; small real gain | Medium: another daily number |
| (c) Full calorie counting | High: database, search, portions, upkeep | High for a few people | Highest |

**Evidence on risk is mixed.** A review of 38 studies linked diet and fitness apps with more disordered eating, but could not show cause [[Anderberg 2025]](https://doi.org/10.1016/j.bodyim.2024.101836). A 12-month randomised trial of 250 adults with overweight or obesity found no increase from MyFitnessPal or daily weighing [[Jospe 2018]](https://doi.org/10.1002/osp4.168). Caution is sensible because the app cannot know who is at risk.

### Version 1: option (a)

- **Week view:** seven days with breakfast, lunch, dinner and optional snacks. Slots can be renamed, moved or removed.
- **Each meal:** foods, household portions, a note, and tags for protein food, starchy food, and fruit or vegetable.
- **Actions:** copy a meal, day or week; swap a food; apply to **this week only** or **this and all future weeks**. Past weeks never change.
- **Swap:** choose from the same food role, filtered by allergies and diet type.
- **Tick-off:** optional "eaten", "swapped" or "skipped", with neutral colours.
- **Training days:** show the workout beside the meals, with an optional extra starchy portion. Do not say food must be "earned".
- **Water:** keep the existing optional tracker.

### Later

1. Optional protein estimate, shown as a rounded range and off by default.
2. Shopping list made from the week, and saved recipes.
3. Calorie numbers only if the user asks, hidden by default. I would not plan for barcodes.

### Safety rules

- No calorie targets, fasting timers, goal-weight countdowns or "good/bad" food labels.
- No streaks, red warnings or missed-meal alerts.
- If someone is under 18, pregnant, breastfeeding or has a listed condition, show the planner without targets and suggest a professional.
- Any later weight-change goal should refuse rates faster than the official range above.
- Make meal tracking and body weight easy to hide, separately.

## 6. Sample one-day charts (original proposals)

These are examples, **not prescriptions**. They suit no particular person, because weight, goal, allergies and preferences are unknown. **Calories were not calculated.** Adjust starchy foods, oils and nuts to appetite and need.

**Method:** protein = grams eaten × protein per 100 g ÷ 100. Portions mostly follow the [BDA](https://www.bda.uk.com/resource/food-facts-portion-sizes.html). Two exceptions are my assumptions: two eggs count as 100 g without shell, and 200 ml milk or soya drink counts as 200 g. Fruit, salad and other vegetables marked † are **not counted**, so real totals will be a little higher.

### USDA values used (protein per 100 g)

| Food | g | Food | g |
|---|---|---|---|
| [Egg, whole, raw](https://fdc.nal.usda.gov/food-details/171287/nutrients) | 12.6 | [Oats, dry](https://fdc.nal.usda.gov/food-details/173904/nutrients) | 13.2 |
| [Chicken breast, roasted](https://fdc.nal.usda.gov/food-details/171477/nutrients) | 31.0 | [Milk, 2% fat](https://fdc.nal.usda.gov/food-details/746778/nutrients) | 3.36 |
| [Salmon, farmed, cooked](https://fdc.nal.usda.gov/food-details/175168/nutrients) | 22.1 | [Yogurt, plain, whole](https://fdc.nal.usda.gov/food-details/2259793/nutrients) | 3.82 |
| [Lentils, boiled](https://fdc.nal.usda.gov/food-details/172421/nutrients) | 9.02 | [Greek yogurt, whole](https://fdc.nal.usda.gov/food-details/2259794/nutrients) | 8.78 |
| [Chickpeas, boiled](https://fdc.nal.usda.gov/food-details/173757/nutrients) | 8.86 | [Soya drink, unsweetened](https://fdc.nal.usda.gov/food-details/1999630/nutrients) | 3.55 |
| [Tofu, firm (nigari)](https://fdc.nal.usda.gov/food-details/172448/nutrients) | 9.04 | [Peanut butter](https://fdc.nal.usda.gov/food-details/172470/nutrients) | 22.2 |
| [Tofu, firm (calcium sulfate)](https://fdc.nal.usda.gov/food-details/172475/nutrients) | 17.3 | [Wholemeal bread](https://fdc.nal.usda.gov/food-details/172688/nutrients) | 12.4 |
| [White rice, cooked](https://fdc.nal.usda.gov/food-details/168878/nutrients) | 2.69 | [Broccoli, boiled](https://fdc.nal.usda.gov/food-details/169967/nutrients) | 2.38 |

I read these through USDA's official search API on the research date. The links are the matching record pages.

### Mixed diet: about 86 g protein

| Meal | Foods and portions | Calculation | Swaps |
|---|---|---|---|
| Breakfast | 2 eggs, 2 slices wholemeal bread (70 g), 1 fruit† | 12.60 + 8.68 = **21.3** | Oats with milk; yogurt and nuts |
| Lunch | Chicken, deck-of-cards size (90 g); cooked rice (150 g); bowl of salad† | 27.90 + 4.04 = **31.9** | Palm of salmon (140 g = 30.9 g); beans |
| Snack | Pot of Greek yogurt (150 g), 1 fruit† | **13.2** | Plain yogurt (5.7 g); handful of nuts |
| Dinner | Lentils, 4 tbsp (150 g); rice (150 g); broccoli, 3 tbsp (80 g); tomatoes† | 13.53 + 4.04 + 1.90 = **19.5** | Chickpeas; potatoes or flatbread for rice |

### Vegetarian: about 92 g protein

| Meal | Foods and portions | Calculation | Swaps |
|---|---|---|---|
| Breakfast | Oats, 3 tbsp (40 g); glass of milk (200 ml); peanut butter (30 g); 1 fruit† | 5.28 + 6.72 + 6.66 = **18.7** | Eggs on toast; seed butter |
| Lunch | Chickpeas, 4 tbsp (150 g); 2 slices bread (70 g); plain yogurt (150 g); salad† | 13.29 + 8.68 + 5.73 = **27.7** | Lentils; flatbread |
| Snack | Pot of Greek yogurt (150 g), 1 fruit† | **13.2** | Fortified soya drink (200 ml = 7.1 g) |
| Dinner | 2 eggs; lentils (150 g); rice (150 g); broccoli (80 g); carrots† | 12.60 + 13.53 + 4.04 + 1.90 = **32.1** | No eggs: tofu (100 g = 9.0–17.3 g) |

### Vegan: about 80 g protein (88 g with higher-protein tofu)

| Meal | Foods and portions | Calculation | Swaps |
|---|---|---|---|
| Breakfast | Oats (40 g); fortified soya drink (200 ml); peanut butter (30 g); 1 fruit† | 5.28 + 7.10 + 6.66 = **19.0** | Seed butter; toast |
| Lunch | Lentils (150 g); rice (150 g); salad†; 1 fruit† | 13.53 + 4.04 = **17.6** | Chickpeas; bread for rice |
| Snack | Fortified soya drink (200 ml); 1 slice bread (35 g); peanut butter (15 g) | 7.10 + 4.34 + 3.33 = **14.8** | Handful of nuts or seeds |
| Dinner | Tofu, 4 tbsp (100 g); chickpeas (150 g); rice (150 g); broccoli (80 g); peppers† | 9.04 + 13.29 + 4.04 + 1.90 = **28.3** | Beans for tofu |

Vegans need a planned source of vitamin B12 and iodine, from fortified food or a supplement. Calcium-set tofu and fortified drinks help with calcium [[NHS]](https://www.nhs.uk/live-well/eat-well/how-to-eat-a-balanced-diet/the-vegan-diet/).

**What the totals mean.** 86 g equals 1.6 g/kg for a 54 kg person, but 1.2 g/kg for a 72 kg person. The same chart can be plenty for one person and short for another.

**Tofu warning.** The two USDA firm tofu records differ almost twofold. Use the packet label.

## 7. Onboarding questions

1. Are you 18 or over? Do any of these apply: pregnancy, breastfeeding, kidney disease, diabetes, another condition affecting diet, or an eating disorder now or in the past? *(You can choose "prefer not to say"; targets then stay off.)*
2. What do you eat: mixed, vegetarian (eggs? dairy?), vegan, or other rules?
3. Any allergies or foods to avoid?
4. Which country or cuisine do you usually cook from, and which measures do you use?
5. What is your goal: a regular routine, support for strength, or a slow weight change?
6. How many meals suit your day, and when do you train?

Ask for body weight only if protein estimates are turned on.

| Choice | Depends on |
|---|---|
| Foods, portions, official guide to follow | Country and preferences |
| Swap list | Allergies and diet type |
| Protein estimate | Weight, goal and health answers |
| Whether any target appears | Age and health answers |

## 8. Not verified

- **Gym practice:** no authoritative source found.
- **USDA values:** the shared demo key hit its limit, so I did not collect calories, fibre or values for fruit, other vegetables, paneer or nuts. I did not recheck the records on their web pages.
- **Full Indian 2024 guidelines:** the PDFs were missing or too large to open. I used NIN's policy brief.
- **Australian guidelines:** the official page blocked access, so they are left out.
- **Ciqual 2025 licence and size, BLS size, and the USDA recipe site:** not confirmed.
- **Cronometer offline today:** only old forum statements found.
- **The joint dietetic/ACSM paper is from 2016.** A joint update is under way [[Dietitians of Canada, extract only]](https://www.dietitians.ca/News/2026/Call-for-Lead-DC-Author-Nutrition-and-Athletic-Per).
- **Licence notes are a plain reading, not legal advice.**
