# FitSync - Deployment and Distribution

## Is Google Play Store deployment required?

**No. Google Play Store publication is optional.** For personal use by two people, both users can install the same signed Android APK directly. Public Play Store listing is not required for Firebase authentication or cloud synchronization.

## Recommended distribution

| Stage | Method | Purpose |
|---|---|---|
| Development | Android Studio run/debug | Install and test builds |
| Remote testing | Firebase App Distribution (optional) | Distribute test builds to invited testers |
| Personal use | Privately shared signed APK | Install the same release build on both phones |
| Wider public release | Google Play Store (optional) | Broader distribution and managed updates |

**Initial decision:** Use a privately shared signed APK. Do not create a public Play Store listing unless public distribution becomes necessary.

## What is deployed?

1. **Android app:** The Kotlin/Jetpack Compose app is built into an APK and installed on both smartphones. Each person signs in with their own Firebase Authentication account.
2. **Cloud backend:** Firebase hosts authentication and Firestore data. Both app installations connect to the same Firebase project over the internet.

A separate website, VPS, domain, or custom server is not required for the initial version. Firebase is the managed backend.

## Initial setup and release workflow

1. Create a Firebase project.
2. Register the Android app using the exact application ID configured in Gradle.
3. Configure Firebase Authentication and Cloud Firestore.
4. Add and test Firestore Security Rules before using real personal data.
5. Build and test the app on a physical Android device.
6. Generate a **signed release APK** from Android Studio.
7. Install the APK on both phones and sign in with separate accounts.
8. Verify synchronization and confirm that family access is read-only.
9. Back up the signing key and passwords securely. Never commit them to Git or share them with testers.

Android may require the recipient to allow installation from the app used to open the APK. The exact wording varies by Android version and device manufacturer.

## Updates

For private APK distribution, build a newer signed APK and share it with both users. Normal in-place updates must retain the same application ID and signing identity, and use a higher version code.

Firebase App Distribution is an optional convenience for pre-release builds. Google Play internal or closed testing is also optional and is not a prerequisite for private use.

## Security and operational requirements

- Use Firebase Authentication; do not share one login between the two users.
- Enforce owner/viewer permissions in Firestore Security Rules, not only in the UI.
- The brother's account must only read data the owner explicitly shared.
- Revoking a family connection must block subsequent reads through backend rules.
- Do not place service-account credentials or private signing material in the Android app or source repository.
- Test access control with both accounts before entering real data.
- Monitor Firebase quotas and pricing as usage grows. Check current Firebase pricing before relying on a particular quota.

## Decision summary

**No Google Play Store deployment for the initial release.** Build a signed APK and install it privately on both smartphones. Use Firebase Authentication and Firestore for cloud services and synchronization. Revisit Play Store publication only if public distribution or simpler managed updates become necessary.
