# Firebase setup

Register the Android app with application ID `com.fitsync.app` in the
development Firebase project. Download its `google-services.json` and place it
in the `app/` directory. The Google Services Gradle plugin reads that file;
its project-specific values are not committed to Git.

The app module declares Firebase Authentication and Cloud Firestore SDKs, but
does not yet perform sign-in or database operations. Before Phase 1, enable the
Email/Password provider and create the Firestore database in production mode
in the selected `asia-south1` (Mumbai) region. Keep its default-deny rules
until owner-only rules are designed and tested.

The Firebase BoM is pinned to `34.19.0` for the current Android Studio Panda 4
and AGP 9.2 toolchain. BoM `35.3.0` selects Firebase Auth `25.0.0`, whose Kotlin
metadata is newer than the Kotlin compiler bundled with this toolchain. Revisit
the BoM when the Android build toolchain is upgraded and validate the build.

Never add service-account credentials or private signing keys to this
repository. Do not paste Firebase config contents or credentials into chat.
