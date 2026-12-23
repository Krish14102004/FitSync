<!--
FitSync project memory / handoff log

KEEP THIS FILE EMPTY OF PROJECT STATUS AT INITIAL CREATION.
Do not add a guessed completion status.

Update this file regularly as implementation progresses. Record:
- What has been completed (with concrete evidence such as files, screens, tests, or commits).
- What is currently being worked on.
- The exact file(s) or module(s) currently being edited.
- Decisions made and the reason for each decision.
- Known bugs, blockers, and unresolved questions.
- The next specific task.

When updating, use dated entries. Do not mark a task complete unless it has actually been implemented and verified.
Suggested entry format:

## YYYY-MM-DD
- Completed:
- Currently working on:
- Files being edited:
- Decisions:
- Blockers:
- Next:
-->


## 2026-12-23
- Completed: Added deployment and distribution guidance in `deployment.md`; linked it from `README.md`; added the deployment decision to `architecture.md`.
- Current project state: Documentation/scaffold only. This change does not create or verify a buildable Android app, Firebase project, signed APK, or deployed backend.
- Decisions: Google Play Store publication is optional. Initial personal distribution will use a privately shared signed APK. Firebase Authentication and Firestore remain the managed cloud backend; no separate VPS/domain/custom server is planned for the initial release.
- Next: Begin Phase 0 by creating the Gradle Android project, app module, manifest, Kotlin/Compose entry point, and Firebase configuration placeholders; then build and run a minimal app before implementing features.
