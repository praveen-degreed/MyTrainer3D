---
name: app-ui
description: Builds screens and components in the app's visual style with Compose. Use when creating or changing anything the user sees.
---

# App UI

The clickable prototype is the reference for layout and flow. Ask for its link if you do not have it.

## Style
| Token | Value |
|---|---|
| Background | `#FFFFFF` |
| 3D stage and quiet surfaces | `#E6E9ED` |
| Text and main dark surface | `#14171C` |
| Second text | `#4A525D` |
| Muscle red: main action, trained muscles, done | `#D3352B` |
| Headings and numbers | Barlow Condensed Bold |
| Body text | Barlow |

Define each once in `:core:ui` and use it by name. Red always means "main action" or "done", so do not use it as decoration.

## Rules
- Look in `:core:ui` first. Rows, pills, steppers, the week list, sheets and the 3D stage are shared components.
- Touch targets are at least 48 dp. The workout screen must work one-handed.
- Support large font sizes and TalkBack. Never show state by colour alone.
- Respect the phone's reduced-motion setting.
- Use short, simple English. Buttons say what happens: "Use this plan", not "Submit".
- Never shame the user for a missed day or meal.

Check each screen at normal and 200% font size, and on a small phone.
