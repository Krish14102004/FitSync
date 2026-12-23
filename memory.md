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

## 2026-12-24
- Completed: Phase 0 exit criteria verified: buildable Android project, one passing unit test, successful lint, emulator install/launch, and responsive placeholder navigation. Added Gradle wrapper/project and app module, manifest, Hilt setup, Compose theme/navigation placeholders, `.editorconfig`, Firebase Gradle wiring, and setup documentation. Owner registered app ID `com.fitsync.app`, placed `google-services.json` in `app/` (contents not read), and reports Firebase Authentication/Firestore console setup complete.
- Active phase/task: Phase 1 — Authentication and profile. No authentication or profile code has been implemented yet.
- Decisions: Used AGP 9.2.0 + Gradle 9.4.1 because Android Studio Panda 4 supports AGP through 9.2. Used Compose BOM 2026.09.00 and SDK API 37.0 because the newer BOM required API 37.1, beyond this Studio/AGP combination. Minimum SDK is 26. Added Google Services plugin 4.6.0. Pinned Firebase BoM to 34.19.0 after 35.3.0 resolved Auth 25.0.0 with Kotlin metadata 2.4.0, incompatible with this toolchain's Kotlin 2.2.10.
- Files created/modified: `.editorconfig`; root Gradle settings/build/properties and wrapper; `gradle/libs.versions.toml`; app Gradle/manifest/resources; `FitSyncApplication.kt`, `MainActivity.kt`, design-system and navigation sources; `AppDestinationTest.kt`; `firebase/README.md`; `README.md`; this file. Existing `.idea` metadata and package placeholder files were preserved.
- Commands/tests: Owner reported JDK 17 at `C:\Program Files\Java\jdk-17`, SDK at `C:\Users\HP\AppData\Local\Android\Sdk`, and Android Studio Panda 4. Initial build attempts exposed an invalid `JAVA_HOME` (JDK 23 path), unset SDK environment, and Kotlin metadata incompatibility with Firebase BoM 35.3.0. With process-local JDK/SDK overrides and Firebase BoM 34.19.0, `.\gradlew.bat testDebugUnitTest lintDebug assembleDebug` passed; one unit test passed (0 failures), lint passed, and `processDebugGoogleServices` succeeded. Gradle installed Android SDK Platform 37.0. Owner installed the final Firebase-wired APK on `Pixel_10_Pro` (`emulator-5554`, Android 17) and launched it with `adb shell monkey -p com.fitsync.app 1`; the prior shell UI and all four destinations were confirmed visible and responsive. Owner reports Auth/Firestore console setup complete.
- Decision: Owner chose a new Firebase development project and the permanent Firestore region `asia-south1` (Mumbai).
- Blockers/owner actions: No Phase 0 blockers reported. Firebase client flows, Firestore rules for profile ownership, and account-flow verification remain part of Phase 1. Never share credentials or signing material.
- Next: Inspect the scaffold and implement Phase 1's first bounded unit: email/password authentication with explicit loading/error/signed-out states, followed by profile persistence under the authenticated UID and restrictive Firestore rules.
