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

## 2026-12-24
- Completed: Implemented the first Phase 1 unit: Firebase email/password registration, sign-in, sign-out, session restoration, input validation, and user-safe error/loading UI. Added auth data/domain/repository/use-case and Hilt wiring. No profile persistence or Firestore rules were added in this unit.
- Files created/modified: Auth data source/repository, domain models/repository/use cases, DI module, validator/state/ViewModel/screen and validator test; modified app Gradle dependencies, manifest Internet permission, navigation gate, and auth strings. Fixed Compose `weight` import compile error in `AppNavHost.kt`; also corrected `Arrangement.SpaceBetween`, sign-out use-case naming, and progress-indicator sizing.
- Commands/tests: `.\gradlew.bat testDebugUnitTest lintDebug assembleDebug` with process-local JDK 17 and Android SDK paths — **BUILD SUCCESSFUL**. Kotlin compilation, unit tests, lint, and debug APK assembly passed. The first run failed compilation on the `weight` import; removing that import allowed the full run to pass.
- Active phase/task: Phase 1. This auth unit is implemented and build-verified, but not yet verified by the owner on the emulator/device.
- Blockers/owner actions: Install the debug APK and privately test registration, sign-out, sign-in, and session restoration. Do not send passwords or credential screenshots. No Firebase profile document or restrictive profile rules exist yet.
- Next: After owner confirms auth flows, implement profile persistence keyed to Firebase Auth UID and owner-only Firestore access rules as the next bounded Phase 1 unit.

## 2026-12-24
- Completed: Added Phase 1 profile setup with per-user Firestore documents at `users/{uid}`, profile loading/saving, display name and daily protein target (1–500 g) validation, loading/error/retry states, and owner-only Firestore rules. Existing profile documents retain their original `createdAt` on update. Updated Firebase setup guidance.
- Files created/modified: Added `UserProfile`, profile result/repository/use cases, Firestore profile data source/repository, profile validator/UI state/ViewModel/screen, profile validator tests, and `firebase/firestore.rules`. Updated Firebase DI, signed-in navigation gate, profile strings, Firebase README, and this memory log.
- Commands/tests: Owner reported APK installation succeeded (`adb install -r ...`) and app launch command completed (`adb shell monkey -p com.fitsync.app 1`); they reported the auth tests were running in-app, but did not provide individual flow outcomes. Locally ran `.\gradlew.bat testDebugUnitTest lintDebug assembleDebug` with JDK 17/Android SDK overrides — **BUILD SUCCESSFUL**; unit tests, lint, and debug APK assembly passed. Two compile attempts exposed a ViewModel method-name/scope issue, corrected before the successful run.
- Active phase/task: Phase 1 — profile setup and auth validation. Code/build is verified, but production Firestore rules and the complete two-account access test have not been verified.
- Decisions: Profile stores only authenticated email, display name, daily protein target, and server timestamps; path UID must match signed-in UID. Profile target accepted range is 1–500 g/day. Rules deny profile deletion and all nested documents by default.
- Blockers/owner actions: Publish `firebase/firestore.rules` in Firebase Console before testing profile setup; test registration/profile save/sign-in/relaunch on device and verify a second account cannot read or modify the first account's `users/{uid}` document. Rules have not been deployed or run through Firebase Emulator Suite.
- Next: Owner reviews and publishes the profile rules, then performs device and authorization verification. After those checks, continue remaining Phase 1 work (including account recovery/profile editing if approved) before starting Phase 2.
- Owner follow-up: Owner reports entering a display name and protein target, then signing in and seeing the Home shell; shared screenshot shows the shell with email/sign-out and placeholder destinations. Because the signed-in route requires a successfully loaded profile, this suggests the profile document is present, but its values are not currently rendered anywhere. Home and Nutrition remain placeholders; no profile summary/edit screen exists yet.
- Next clarification: Explain that setup is one-time and not shown after each sign-in; expose saved name/target in a profile summary/settings view if the owner wants it. The daily protein target belongs in the Nutrition experience when that phase is implemented.

## 2026-12-24
- Completed: Added a visible profile summary to the signed-in header (display name and daily protein target) and a Profile action that opens the editable profile form. The editor loads existing values, saves changes through the same UID-scoped Firestore repository, and returns to the shell with the updated summary.
- Files modified: `app/src/main/java/com/fitsync/app/navigation/AppNavHost.kt`, `app/src/main/java/com/fitsync/app/feature/profile/ProfileScreen.kt`, `app/src/main/res/values/strings.xml`, and this file.
- Commands/tests: `.\gradlew.bat testDebugUnitTest lintDebug assembleDebug` with JDK 17/Android SDK overrides — **BUILD SUCCESSFUL**; unit tests, lint, and debug APK assembly passed.
- Active phase/task: Phase 1 — profile/auth. UI code is build-verified; owner still needs to install and exercise the updated profile summary/edit flow. Firestore rules deployment and emulator authorization testing remain unverified.
- Next: Owner installs the new debug APK, confirms the name and target are visible after sign-in, edits/saves them, and checks the updated values persist after sign-out/sign-in. Then complete Firestore rule tests and remaining Phase 1 account recovery before Phase 2.

## 2026-12-24
- Completed: Added Firebase password-reset email flow from the sign-in screen with email validation, loading/error states, and a generic success response that does not reveal whether an account exists. Made the Compose theme dark by default and aligned Android system bars/window background and semantic Material colors with the dark palette. Updated design guidance for mobile feedback/loading and added the original front/back muscle-group wireframe to Phase 2 planning.
- Files created/modified: Auth domain result/repository/use case, Firebase auth data source/repository, auth validator/state/ViewModel/screen, navigation callbacks, auth strings/tests; `Theme.kt`, `Color.kt`, `themes.xml`; `design.md`, `phases.md`, and this file.
- Commands/tests: `.\gradlew.bat testDebugUnitTest lintDebug assembleDebug` with JDK 17/Android SDK overrides — **BUILD SUCCESSFUL**; unit tests, lint, and APK assembly passed. An initial lint run flagged `windowLightNavigationBar` as API 27 while minSdk is 26; removed that item and reran successfully. An earlier resource build caught an unescaped apostrophe; changed the copy and final build passed.
- Active phase/task: Phase 1 — authentication/profile. Code is build-verified; password-reset email delivery and dark appearance still need owner device verification.
- Decisions: Dark theme is the app default; the light palette remains available for a future explicit preference. Hover-prefetch is not applicable to native touch UI. The exercise visual is planned as an original schematic Compose front/back muscle selector in Phase 2, not a medical model or third-party asset.
- Blockers/owner actions: Install the new debug APK and test password reset using an account the owner controls; verify the email/link (including spam) and then sign in using the changed password. No credentials or reset links should be shared in chat. Firestore rule deployment and authorization tests remain unverified.
- Next: Owner verifies the dark UI and reset flow on the emulator. Finish Phase 1 authorization checks, then begin Phase 2 workout plan/exercise library with the planned muscle-group selector.

## 2026-12-24
- Completed: Added a reproducible Firestore Emulator Suite test harness for profile security rules. Five tests pass for owner create/read/update, cross-user read/write denial, unauthenticated access denial, validation/deletion denial, and nested-path denial. Documented local test setup.
- Files created/modified: `firebase/firebase.json`, `firebase/package.json`, `firebase/package-lock.json`, `firebase/firestore.rules.test.cjs`, `.gitignore`, `firebase/README.md`, and this file.
- Commands/tests: `npm.cmd run test:rules` from `firebase/`, with Node 22.12 and Android Studio JBR 21 — **5 passing**. An initial run with the app's JDK 17 failed because the Firestore Emulator requires Java 21; the documented test command uses JDK 21, while Gradle Android builds remain on JDK 17. `git diff --check` will be run after documentation updates.
- Active phase/task: Phase 1 security verification. Emulator rule tests pass; the owner still must ensure these rules are published to the personal Firebase project and verify the app against the deployed rules.
- Decisions: Emulator tests use a fake project ID and do not authenticate to or alter the owner's Firebase project. Test-only packages are isolated under `firebase/`.
- Blockers/owner actions: The installed test-only dependency set reports 21 npm audit findings (15 moderate, 6 high); findings are in development/test tooling and do not enter the Android APK. Do not use these packages in production. Review upgrades when a supported Node/JDK pairing is available. The final tested CLI 15.40 works on JDK 21; CLI 16 requires JDK 25.
- Next: Owner confirms production rules are published and tests account/profile functionality. Then continue Phase 1 exit checks or start Phase 2 muscle selector after confirmation.
