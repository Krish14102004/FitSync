# FitSync — Development Phases

> Build in small, testable increments. Do not start optional AI features before the core tracking and sharing flows are reliable.

## Phase 0 — Project foundation
**Goal:** Create a clean, buildable Android project.

Tasks:
- Create native Android project using Kotlin and Jetpack Compose.
- Configure Gradle, package name, minimum SDK, and version catalog.
- Add Material 3 theme and app navigation shell.
- Configure Hilt and basic app architecture.
- Add linting/formatting conventions and test dependencies.
- Create Firebase project for development.
- Add setup instructions to README.

Deliverable:
- App launches successfully and displays placeholder navigation destinations.

Exit criteria:
- Debug build succeeds.
- App launches on emulator/device.
- Basic unit test runs.

## Phase 1 — Authentication and profile
**Goal:** Support individual accounts.

Tasks:
- Implement registration, sign-in, sign-out, and account recovery.
- Integrate Firebase Authentication.
- Create profile model and profile setup screen.
- Store basic settings and daily protein target.
- Add loading, error, and signed-out states.

Deliverable:
- A user can create an account, sign in, and complete profile setup.

Exit criteria:
- Authentication works across app restarts.
- Users cannot access another user's private profile.

## Phase 2 — Recurring workout plan and exercise library
**Goal:** Configure a weekly workout plan once and reuse it.

Tasks:
- Create exercise library categories: chest, back, shoulders, arms, legs, core.
- Add starter exercise entries and descriptions.
- Add an original, accessible front/back muscle-group wireframe so users can select a focus area; keep it schematic and informational, not medical guidance.
- Build weekly plan editor.
- Allow one or more muscle groups and matching exercise lists to be assigned to each weekday.
- Persist the active plan in Firestore.
- Resolve today's plan from weekday and active plan.
- Add edit/pause/replace behavior.
- Version plans or preserve a snapshot for historical sessions.

Deliverable:
- A saved weekly plan repeats each week until the owner edits it.

Exit criteria:
- Plan appears on correct weekdays across different weeks.
- Editing the plan does not change historical workout sessions.
- Rest days are represented correctly.

## Phase 3 — Workout execution and history
**Goal:** Record what the user actually did.

Tasks:
- Build today's workout screen.
- Start, pause/leave, and finish a workout session.
- Record sets, reps, and weights.
- Mark exercises and sessions complete, partial, or skipped.
- Show previous performance for an exercise.
- Store dated session records and plan snapshots.

Deliverable:
- User can complete a planned workout and review past sessions.

Exit criteria:
- Actual results are separate from planned targets.
- Session history remains stable after plan edits.

## Phase 4 — Nutrition, protein, and favourite foods
**Goal:** Make daily food logging quick and reliable.

Tasks:
- Build daily food diary.
- Add/edit/delete food entries.
- Build favourite-food creation and management.
- Save default serving quantity, unit, and protein value.
- Support quick-add from favourites with quantity adjustment.
- Calculate logged protein, target, and remaining amount.
- Preserve a snapshot of nutrition values in each food log.

Deliverable:
- User can log regular foods quickly and track daily protein.

Exit criteria:
- Totals calculate correctly.
- Editing a favourite does not alter previous diary entries.
- UI labels values as logged/estimated intake.

## Phase 5 — Gym reminders
**Goal:** Remind the owner on planned gym days.

Tasks:
- Add reminder enable/disable setting.
- Configure reminder time.
- Request notification permission where required.
- Schedule reminders based on active weekly plan.
- Reschedule/cancel future reminders when plan changes.
- Avoid reminders on rest days by default.

Deliverable:
- Local gym reminders fire on configured workout days.

Exit criteria:
- Permission denial is handled gracefully.
- Plan edits update future reminders.
- Reminder scheduling survives reboot/app restart as appropriate to chosen Android API.

## Phase 6 — Family Progress Check
**Goal:** Let an approved family member view selected progress remotely.

Tasks:
- Build Family Progress Check entry in the same app.
- Support separate family-member sign-in.
- Create secure invitation and approval flow.
- Model family connection and shared permissions.
- Build read-only family dashboard.
- Enforce access through Firestore Security Rules/trusted backend logic.
- Add owner-side connection management and revocation.
- Test unauthorized access and revocation.

Deliverable:
- Brother can sign into FitSync on his own phone and view authorized progress.

Exit criteria:
- Viewer cannot write to owner records, including through direct API attempts.
- Unconnected users cannot read shared data.
- Revocation blocks future access.
- Chennai/Kota devices synchronize over the internet.

## Phase 7 — Quality, release readiness, and basic analytics
**Goal:** Stabilize the MVP.

Tasks:
- Add weekly summary and basic progress charts if not already included.
- Test offline/poor-network behavior.
- Test date/time and timezone behavior.
- Test security rules with Firebase Emulator Suite.
- Add crash/error reporting only after reviewing privacy implications.
- Improve accessibility and empty/error states.
- Prepare release build and privacy disclosures.

Deliverable:
- Stable MVP suitable for personal use and controlled testing.

Exit criteria:
- Critical flows pass end-to-end tests.
- Production Firebase rules are deployed and reviewed.
- No secrets are committed.

## Deferred Phase 8 — Optional intelligent features
Not part of MVP; only begin after the core app is stable.

Potential tasks:
- AI food photo recognition with user confirmation.
- Barcode scanning.
- Exercise demonstration media.
- Smart exercise suggestions and progressive overload assistance.
- Wearable integrations.
- Body measurements and progress photos.
- Advanced reports.

Exit criteria:
- Each optional feature has a clear user benefit, privacy review, fallback, and measurable acceptance criteria.
