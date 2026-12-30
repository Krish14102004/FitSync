# Firebase setup

Register the Android app with application ID `com.fitsync.app` in the
development Firebase project. Download its `google-services.json` and place it
in the `app/` directory. The Google Services Gradle plugin reads that file;
its project-specific values are not committed to Git.

The app uses Firebase Authentication for email/password accounts and Cloud
Firestore for each account's profile document at `users/{uid}`. Enable the
Email/Password provider and create the Firestore database in production mode
in the selected `asia-south1` (Mumbai) region. The app expects the owner-only
rules in `firestore.rules` to be published before profile setup, weekly-plan,
workout-session, or nutrition synchronization can succeed. Users can access
only their own profile and immutable workout-plan versions. Workout sessions
are also owner-only; a session's plan reference and snapshot must match an
existing immutable plan version, and those historical fields cannot be changed or
deleted. Only in-progress sessions can be updated; completed, partial, or
skipped sessions cannot be reopened. Workout days support a primary
`muscleGroup` plus optional `additionalMuscleGroups`, while existing
single-group plans remain readable without migration; a workout day supports
at most two distinct muscle groups. Rules validate the primary group and limit
the additional-group list to one item; the app's domain validator checks that
the second group is supported and distinct, and that exercises come from the
catalog, match a selected group, and use valid targets.
Food diary records at `users/{uid}/foodLogs/{foodLogId}` are owner-only.
Rules validate their dated-field shape and reasonable quantity/protein bounds;
the app validator additionally checks that the saved protein snapshot matches
the servings and protein-per-serving values. Entries retain their own food and
nutrition snapshots when edited, and only their owner can update or delete
them. Reusable favourite-food templates at
`users/{uid}/favouriteFoods/{favouriteFoodId}` are also owner-only. Rules
validate template fields and up to six serving presets; the app validates the
same shape before saving. Quick-add copies the selected template's name,
serving, and protein values into a new food-log snapshot. Updating or deleting
a template does not update existing food logs. Other nested documents remain
denied until their feature-specific rules are implemented.

Review and publish the rules in the Firebase Console under Firestore Database
> Rules. Use the Firebase Emulator Suite to test owner access, cross-user
denial, and write validation before deploying rules to production.

### Run the local rules tests

The emulator tests use Node.js 22.12 or newer. The currently resolved
Firebase CLI 15.40.0 reports that its Firestore Emulator needs JDK 25 or newer.
Android app builds can continue using the project's JDK 17 configuration.

From PowerShell at the repository root:

```powershell
Set-Location .\firebase
npm.cmd install
$env:JAVA_HOME = 'C:\path\to\JDK-25'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
java -version
npm.cmd run test:rules
```

Replace the example `JAVA_HOME` with the actual installed JDK 25+ directory.
Verify that `java -version` reports 25 or newer before starting the emulator.

The suite starts a local Firestore Emulator with the rules from
`firestore.rules`, runs nineteen profile/workout-plan/workout-session/food-log/
favourite-food authorization and validation cases, then stops the emulator.
It uses a fake project ID and does
not deploy rules or require Firebase login. After the local tests pass,
manually publish the updated `firestore.rules` in the Firebase Console before
using workout-session synchronization against the live project.

The Firebase BoM is pinned to `34.19.0` for the current Android Studio Panda 4
and AGP 9.2 toolchain. BoM `35.3.0` selects Firebase Auth `25.0.0`, whose Kotlin
metadata is newer than the Kotlin compiler bundled with this toolchain. Revisit
the BoM when the Android build toolchain is upgraded and validate the build.

Never add service-account credentials or private signing keys to this
repository. Do not paste Firebase config contents or credentials into chat.
