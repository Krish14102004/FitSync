# FitSync — Design System

> Initial visual direction: modern, calm, focused fitness utility.  
> Theme: dark mode is the app default; the light palette is retained for a future explicit preference.
> Avoid a noisy bodybuilding aesthetic; the app should make daily tracking quick.

## 1. Brand direction
- Product name: FitSync.
- Personality: focused, reliable, encouraging, data-clear.
- Visual language: clean cards, restrained accent color, clear progress indicators.
- Use the same design system for owner and family-viewer experiences.

## 2. Color palette

### Dark theme
| Token | Hex | Use |
|---|---|---|
| Background | `#101412` | Main screen background |
| Surface | `#191F1C` | Cards and sheets |
| Surface elevated | `#222B26` | Elevated panels |
| Primary | `#43C982` | Main actions and progress |
| Primary container | `#173D2B` | Selected/soft accent surfaces |
| Secondary | `#8BB7A0` | Supporting accents |
| Text primary | `#F3F7F4` | Main text |
| Text secondary | `#A9B7AE` | Supporting text |
| Outline | `#35423A` | Borders and dividers |
| Error | `#E56B6F` | Errors/destructive state |
| Warning | `#E7B65C` | Warnings |
| Success | `#43C982` | Completed/success states |

### Light theme
| Token | Hex | Use |
|---|---|---|
| Background | `#F6F8F6` | Main screen background |
| Surface | `#FFFFFF` | Cards and sheets |
| Surface elevated | `#EDF2EE` | Elevated panels |
| Primary | `#16834D` | Main actions and progress |
| Primary container | `#D9F2E3` | Selected/soft accent surfaces |
| Secondary | `#527B65` | Supporting accents |
| Text primary | `#17211B` | Main text |
| Text secondary | `#59675E` | Supporting text |
| Outline | `#D5DED7` | Borders and dividers |
| Error | `#B3261E` | Errors/destructive state |
| Warning | `#8A5A00` | Warnings |
| Success | `#16834D` | Completed/success states |

Use semantic theme tokens rather than hardcoding colors inside individual screens. Check contrast before release.

## 3. Typography
- Preferred font: system default / Roboto for native Android consistency.
- Display values: large, medium-weight numerals for protein totals and workout metrics.
- Screen title: 24–28sp, semibold.
- Section title: 18–20sp, semibold.
- Body: 14–16sp, regular.
- Supporting labels: 12–14sp.
- Buttons: 14–16sp, medium.
- Avoid excessive all-caps labels.
- Respect system font scaling.

## 4. Shape and spacing
- Use an 8dp spacing base.
- Screen horizontal padding: 16–20dp.
- Card corner radius: 16dp.
- Button corner radius: 12–16dp.
- Input corner radius: 12dp.
- Use consistent vertical rhythm; avoid packing too many metrics into one card.
- Touch targets should generally be at least 48dp.

## 5. Core components
- Primary and secondary buttons.
- Outlined and filled text fields.
- Workout-day selector.
- Muscle-group chips.
- Exercise list row.
- Set/rep/weight input row.
- Food favourite card with quick-add action.
- Protein progress indicator.
- Workout completion state.
- Reminder setting row.
- Family connection status card.
- Read-only indicator for family-viewer mode.
- Loading, empty, offline, and error components.

## 6. Main screen guidance

### Owner dashboard
Prioritize:
1. Today's workout and start/resume action.
2. Protein progress and quick-add favourite foods.
3. Gym reminder status.
4. Weekly consistency summary.
5. Family sharing status.

### Workout plan
- Use a seven-day weekly layout.
- Clearly distinguish workout days and rest days.
- Make it obvious that the plan repeats every week.
- Editing the plan should require an explicit save action.
- Show a note that edits apply to future sessions.

### Food diary
- Put favourite foods near the top for fast entry.
- Make serving quantity easy to adjust.
- Show protein per serving and the amount being logged.
- Make the daily total and remaining target prominent.

### Family Progress Check
- Clearly label the view as read-only.
- Show only information the owner has shared.
- Include last-updated/sync status.
- Do not show private controls or editable fields.

## 7. Motion and feedback
- Use subtle transitions for navigation and completion.
- Provide immediate visual feedback when a set or food entry is saved.
- Use progress animation sparingly.
- Avoid celebratory animation for every minor action.
- Always pair color with text or icon so state is not color-only.
- Prefer a brief pulse or state change to confirm an action; do not make users wait for decorative motion.
- Expand the relevant control in place when possible, and use short crossfades instead of blank or white transition frames.
- Keep layouts stable while loading; use reserved space and a small progress indicator when completion time is unknown. Show percentages only when measurable.
- Optimistic changes are appropriate only for reversible local interactions; clearly distinguish pending changes from server-confirmed sync.
- Android has no hover interaction: do not add hover-only prefetch. Keep primary tap targets at least 48dp and limit simultaneous choices to reduce decision time.
- Provide explicit retry after recoverable failures. Do not silently retry or show fake progress.

## 8. Accessibility
- Support dark and light themes.
- Maintain readable contrast.
- Support large system font sizes.
- Provide content descriptions for meaningful icons.
- Do not rely on color alone for workout, nutrition, or sharing status.
- Keep touch targets comfortable and layouts usable on smaller Android devices.
