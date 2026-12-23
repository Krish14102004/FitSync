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
1. Install Android Studio and a compatible JDK.
2. Open the Android project in Android Studio.
3. Create a Firebase project and register the Android application.
4. Configure Firebase using the official Android setup instructions.
5. Add the required Gradle dependencies.
6. Run the app on an emulator or physical Android device.

The initial scaffold contains planning documents and a proposed source layout. Android source/build files are to be generated during Phase 0.

## Important product decisions
- The weekly workout plan repeats until edited.
- Historical workout sessions preserve the plan snapshot used when performed.
- Favourite foods are reusable templates; daily food logs are separate records.
- Gym reminders are included in the core scope.
- AI food recognition and other advanced features are optional/deferred.
- The family member uses a separate account in the same app and receives read-only access only after owner approval.
