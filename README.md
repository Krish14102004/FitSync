# FitSync

FitSync is a native Android fitness and nutrition tracker with recurring workout planning, favourite-food quick logging, gym reminders, and owner-controlled family progress sharing.

## Documentation
- [Product requirements](PRD.md)
- [Architecture and folder structure](architecture.md)
- [Engineering and security rules](rules.md)
- [Development phases](phases.md)
- [Deployment and distribution](deployment.md)
- [Design system](design.md)
- [Project memory / handoff log](memory.md)

## Platform
- Android only
- Kotlin
- Jetpack Compose
- Firebase Authentication
- Cloud Firestore

## Deployment decision
- Google Play Store publication is optional and is not required for personal use.
- The initial release can be distributed as a privately shared, signed APK installed on both phones.
- Firebase Authentication and Cloud Firestore provide the shared cloud backend; no separate VPS, domain, or custom server is required initially.
- See [deployment.md](deployment.md) for the release and security workflow.

## Initial setup
### Requirements
- Android Studio Panda 4 or a newer version that supports Android Gradle Plugin 9.2.
- JDK 17. Android Studio's bundled JDK is recommended; the Gradle wrapper uses it when configured in Android Studio.
- Android SDK Platform 37.0. Install it from **Tools > SDK Manager > SDK Platforms**.
- A running emulator or an Android phone with USB debugging enabled to install the app.

VS Code can be used to edit the project. Android Studio is still useful for SDK management, Gradle sync, and starting an emulator.

### Build and test on Windows
Open a PowerShell terminal in the repository root and run:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleDebug
```

The debug APK is created at `app\build\outputs\apk\debug\app-debug.apk`.
With an emulator or authorized phone running, install the debug build with:

```powershell
.\gradlew.bat installDebug
```

Open the repository root (the folder containing `settings.gradle.kts`) in Android Studio to sync the Gradle project, or continue to use VS Code and its integrated terminal.

If building from VS Code, make sure `JAVA_HOME` points to a JDK 17 installation and that `ANDROID_HOME` or the ignored `local.properties` file identifies your Android SDK. These are machine-specific settings and must not be committed.

### Firebase status
The Android module is wired for Firebase using the Google Services Gradle plugin and Firebase BoM, with Authentication and Firestore SDK dependencies declared. No sign-in screens, Firebase data operations, or security rules are implemented yet; those belong to Phase 1. The project-specific `google-services.json` belongs in `app/` and is ignored by Git. See [firebase/README.md](firebase/README.md) for setup and security notes.

The initial scaffold contains planning documents and a proposed source layout. Android source/build files are to be generated during Phase 0.

## Important product decisions
- The weekly workout plan repeats until edited.
- Historical workout sessions preserve the plan snapshot used when performed.
- Favourite foods are reusable templates; daily food logs are separate records.
- Gym reminders are included in the core scope.
- AI food recognition and other advanced features are optional/deferred.
- The family member uses a separate account in the same app and receives read-only access only after owner approval.
