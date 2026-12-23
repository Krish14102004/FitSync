# FitSync — Engineering Rules and Boundaries

## 1. General engineering principles
- Build a native Android application using Kotlin and Jetpack Compose.
- Follow MVVM with repository and use-case separation.
- Keep composables focused on rendering and UI events.
- Keep business logic out of composables and Activities.
- Prefer immutable UI state and unidirectional data flow.
- Use Kotlin Coroutines and Flow for asynchronous operations.
- Use dependency injection consistently; do not construct repositories throughout the UI.
- Keep functions small and name types/functions by their responsibility.
- Avoid premature abstraction and unnecessary frameworks.

## 2. Libraries and technology choices

### Use
- Jetpack Compose and Material 3 for UI.
- Navigation Compose for navigation.
- ViewModel and Lifecycle libraries for lifecycle-aware state.
- Kotlin Coroutines and Flow for asynchronous work.
- Hilt for dependency injection.
- Firebase Authentication and Cloud Firestore for cloud identity/data.
- Room and DataStore when local persistence/preferences are needed.
- WorkManager for deferrable scheduled work; use exact alarms only if the product requirement truly needs exact timing and Android policy/permission requirements are met.
- JUnit and Compose UI testing tools for tests.

### Avoid unless a documented decision justifies them
- React or React Native in this native Android project.
- Multiple competing dependency-injection frameworks.
- Multiple networking/database libraries solving the same problem.
- Unmaintained libraries or libraries with unclear ownership.
- Adding a library for a trivial function that can be safely implemented with platform APIs.
- Hardcoding dependency versions in multiple modules; use a version catalog when the project is configured for it.
- Experimental APIs in core flows without a fallback.

## 3. Code organization
- UI code belongs in the relevant `feature/` package.
- Shared UI tokens/components belong in `core/designsystem/`.
- Android/Firebase/Room implementation details belong in `data/`.
- Business rules belong in `domain/`.
- Do not let domain models import Firebase or Android framework types.
- Keep feature-specific components inside their feature until reuse is real.
- Add tests for calculation logic, plan recurrence, permissions, and repository behavior.

## 4. Error handling
- Never silently swallow exceptions.
- Do not use empty `catch` blocks.
- Map low-level exceptions to typed, user-safe error states.
- Log diagnostic details without logging passwords, tokens, invitation codes, or sensitive personal data.
- Show actionable messages for network failure, sign-in failure, permission denial, and invalid input.
- Distinguish loading, success, empty, offline, and error states.
- Retry only operations that are safe to retry; avoid duplicate food logs or workout sessions.
- Use idempotent identifiers or transaction/batch strategies where duplicate writes are a risk.
- Do not tell the user data is synced until the backend confirms success.

## 5. Data integrity rules
- Store timestamps consistently; use server timestamps for authoritative cloud events where appropriate.
- Store dates with an explicit timezone strategy. A workout's scheduled local date should not shift unexpectedly when the user travels.
- Validate quantities and protein values; reject negative values and unreasonable input.
- Preserve historical workout session snapshots when a recurring plan is edited.
- Preserve historical food log snapshots when a favourite food is edited.
- Do not derive a user's actual food intake from an unconfirmed AI guess.
- Use decimal-safe numeric handling for nutrition values; define rounding rules centrally.
- Do not overwrite history when recomputing summaries. Summaries must be rebuildable from source records.

## 6. Security and family-sharing boundaries
- Every user can read/write only their own private records by default.
- Family viewers receive only explicitly shared read permissions.
- A family viewer must never be able to create, update, or delete the owner's workouts, food logs, goals, profile, or plans.
- Enforce authorization in Firestore Security Rules and trusted backend logic, not only in UI visibility.
- Never trust a `role` or `ownerUid` supplied by an untrusted client without validating it.
- Invitation tokens must be random, short-lived, single-use where practical, and stored/validated securely. Do not store raw invitation secrets in broadly readable documents.
- Rate-limit invitation creation and redemption through trusted backend logic where applicable.
- Owner must be able to revoke a connection.
- After revocation, subsequent reads must be denied by server rules. Do not rely only on hiding the viewer screen.
- Do not expose email addresses, phone numbers, or unrelated account information to family viewers.
- Do not commit Firebase service-account keys, API secrets, signing keys, or local configuration containing secrets.
- Use Firebase App Check where appropriate and configure production rules before release.
- Test Firestore rules with the Firebase Emulator Suite.

## 7. AI boundaries (deferred feature)
AI photo recognition is optional and is not part of the initial MVP.

If introduced later:
- Treat model output as an estimate, never as verified nutrition data.
- Ask the user to confirm detected foods and serving quantities before logging.
- Never silently add a guessed meal to the diary.
- Show uncertainty and allow manual correction.
- Do not claim that a photograph can reliably determine exact grams, ingredients, cooking oil, or protein content.
- Do not provide diagnosis, treatment, or medical claims.
- Do not recommend extreme calorie/protein targets or unsafe training practices.
- Do not let AI change a workout plan or nutrition target without explicit user approval.
- Keep personal data sent to an AI service to the minimum necessary and disclose the data flow.
- Provide a manual fallback if the AI service is unavailable.

## 8. UX and accessibility
- Provide loading, empty, error, and offline states.
- Use accessible color contrast and scalable text.
- Do not communicate status through color alone.
- Keep important actions reachable and touch targets comfortable.
- Confirm destructive actions such as deleting history or revoking family access.
- Clearly distinguish planned workout from completed workout.
- Clearly distinguish logged protein from verified intake.

## 9. Definition of done
A feature is not complete until:
- Acceptance criteria are met.
- Input validation exists.
- Loading/empty/error states exist.
- Relevant unit/UI tests pass.
- Security rules are updated and tested if data access changes.
- Documentation and `memory.md` are updated.
