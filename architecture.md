# FitSync — Architecture and Application Flow

> Platform decision: Native Android using Kotlin + Jetpack Compose.  
> Note: The earlier planning note mentioned React, but the confirmed platform choice is Android-only with Kotlin + Jetpack Compose. This document follows that confirmed choice. React is not part of this architecture.

## 1. Technology stack

| Layer | Technology | Responsibility |
|---|---|---|
| Android UI | Kotlin + Jetpack Compose + Material 3 | Screens and UI components |
| Navigation | Navigation Compose | Navigation between app destinations |
| Architecture | MVVM, repository pattern | UI state and separation of concerns |
| Dependency injection | Hilt | Dependency management |
| Async/state | Kotlin Coroutines + Flow | Background work and observable state |
| Local persistence | Room + DataStore | Offline cache and user preferences |
| Backend | Firebase | Managed backend services |
| Authentication | Firebase Authentication | Account identity |
| Cloud database | Cloud Firestore | User data and synchronization |
| Push notifications | Firebase Cloud Messaging | Remote notifications if needed |
| Local reminders | WorkManager | Deferrable local gym reminders; exact alarms are not required |
| Image storage | Firebase Storage (deferred unless needed) | Optional user media |
| Testing | JUnit, MockK, Compose UI Test | Unit and UI testing |
| Build | Gradle Kotlin DSL | Build configuration |

Use Firebase BoM to align Firebase dependency versions. Confirm current Android/Firebase compatibility during implementation rather than copying stale version numbers into this document.

## 2. High-level architecture

```text
FitSync Android App
|
+-- Owner experience
|   +-- Dashboard
|   +-- Weekly workout plan
|   +-- Exercise library
|   +-- Workout session
|   +-- Food diary
|   +-- Favourite foods
|   +-- Protein summary
|   +-- Gym reminders
|   +-- Sharing controls
|
+-- Family viewer experience
|   +-- Family Progress Check
|   +-- Shared progress dashboard (read-only)
|
+-- Presentation layer (Compose screens + ViewModels)
|
+-- Domain layer (models, use cases, validation)
|
+-- Data layer (repositories, local data sources, remote data sources)
|
+-- Firebase services
    +-- Authentication
    +-- Firestore
    +-- Cloud Messaging (optional)
```

## 3. Application flow

### 3.1 Sign-in and role-aware navigation
- User signs in through Firebase Authentication.
- App loads the user's profile and active family connections.
- The same application supports owner and family-viewer experiences.
- A user may be an owner of their own data and a viewer of another person's shared data.
- Do not treat the account role as a single global role if a user can have both relationships.
- Route to the correct screen based on the selected context and verified connection permissions.

### 3.2 Recurring workout plan
- Owner assigns each weekday as unscheduled, rest, or a workout with one or two muscle groups and planned exercises.
- A workout target stores exercise ID/name snapshot, sets, reps, and optional weight in kilograms.
- The weekly schedule repeats until the owner pauses it or saves a replacement version.
- Saving creates an immutable `users/{uid}/workoutPlans/vN` document and atomically updates the profile's `activeWorkoutPlanId` and `workoutPlanStatus` fields.
- Pausing/resuming changes only the profile status; it does not edit the plan version.
- Firestore rules allow only the owner to read plan versions, validate weekday/status/primary-muscle-group combinations and the one-additional-group shape, and deny version updates/deletes. Workout-day documents retain `muscleGroup` as the primary group and may include `additionalMuscleGroups`; older single-group versions remain readable unchanged. The domain validator ensures the additional group is supported and distinct, each planned exercise belongs to one of the selected groups and comes from the starter catalog, and targets are valid before app saves; Firestore rules do not validate additional group names, exercise IDs, exercise-to-group pairing, or target ranges.
- Workout sessions are stored under `users/{uid}/workoutSessions/{sessionId}`. Each entry stores its scheduled local date, immutable plan ID/version and workout-day snapshot, plus separately editable actual set results while in progress. Firestore rules require the snapshot to match that owner's immutable plan version, allow owner-only reads/writes, prevent changes to the scheduled date/plan reference/snapshot/start time after creation, require a finish timestamp for terminal statuses, deny reopening terminal sessions, and deny deletion.
- Session history is currently queried newest-first with a limit of 100 entries. Domain validation checks actual set values before saves and when parsing history; Firestore also validates session shape/status and preserves the plan snapshot, but does not independently range-check each value inside `exerciseResults`.

### 3.3 Food logging
- A `FoodLog` is a dated record, independent from any reusable favourite-food template.
- Store the food name, serving quantity and unit, protein per serving, and calculated protein amount as snapshots on the log.
- Sum each entry's saved `proteinGramsSnapshot` for the selected date; compare that logged/estimated total with the profile's daily target.
- Editing or deleting a diary entry is explicit. Editing or deleting a favourite later must not modify saved food logs.
- Favourite templates have an owner-scoped default quantity, serving unit, protein estimate per serving, and up to six reusable quantity presets. Quick-add copies the currently selected template values into a new dated log; the log's copied values remain stable if the template changes.
- The diary permits manual entry, date navigation, favourite management, quick-add, and quantity adjustment before logging.

### 3.4 Gym reminders
- Reminder preferences are stored locally in Preferences DataStore and scoped by Firebase user ID. No reminder data is uploaded to Firestore.
- WorkManager schedules one-time work for each workout weekday in the active recurring plan. Rest/unscheduled days and paused plans do not produce reminders.
- Each work request is versioned so plan edits, pause/resume, time changes, and disabling reminders cancel stale work and rebuild the schedule.
- A reminder posts to an Android notification channel after the user grants notification permission on Android 13+. A denied permission leaves reminders disabled and provides a link to app notification settings.
- WorkManager persists work across process restarts and device reboots. Delivery is deferrable and may be delayed by Android battery restrictions; no exact-alarm permission is requested.

### 3.5 Family Progress Check
- Owner creates a time-limited invitation or request.
- Family member authenticates independently.
- Owner approves the connection.
- Backend stores a relationship record and sharing permissions.
- Family viewer reads only an explicitly shared projection/collection or data allowed by Firestore Security Rules.
- All writes to owner records are denied to the viewer.
- Owner can revoke the connection; rules must then deny future reads.

## 4. Suggested Firestore data model

```text
users/{ownerUid}
  email
  displayName
  dailyProteinTargetGrams
  createdAt
  updatedAt
  activeWorkoutPlanId?   # e.g. "v2"
  workoutPlanStatus?     # "ACTIVE" or "PAUSED"

users/{ownerUid}/workoutPlans/{versionId}
  version                # positive integer matching versionId, e.g. 2
  createdAt
  weeklySchedule:
    MONDAY:
      dayOfWeek           # matches the map key
      status              # "UNSCHEDULED", "REST", or "WORKOUT"
      muscleGroup         # primary group; null unless status is "WORKOUT"
      additionalMuscleGroups? # one optional extra group; omitted for legacy/single-group days
      exercises:
        {exerciseId}:
          nameSnapshot
          targetSets
          targetReps
          targetWeightKg   # nullable

users/{ownerUid}/workoutSessions/{sessionId}
  scheduledDate          # owner's local date in yyyy-MM-dd format
  planId                 # immutable plan version, e.g. "v2"
  planVersion
  planSnapshot           # exact weekday entry copied from the immutable plan
  status                 # IN_PROGRESS, COMPLETED, PARTIAL, or SKIPPED
  startedAt
  completedAt?           # null until finished
  exerciseResults:       # actual values; kept separate from planSnapshot
    - exerciseId
      sets:
        - setNumber
          repetitions?
          weightKg?
          isCompleted
  createdAt
  updatedAt

users/{ownerUid}/favouriteFoods/{favouriteId}
  name
  defaultQuantity
  servingUnit
  proteinPerServingGrams
  servingPresets:          # list of {id, label, quantity}; max 6
    - id
      label
      quantity
  createdAt
  updatedAt

users/{ownerUid}/foodLogs/{foodLogId}
  consumedDate           # owner's local date in yyyy-MM-dd format
  foodNameSnapshot
  quantity
  servingUnitSnapshot
  proteinPerServingGramsSnapshot
  proteinGramsSnapshot
  sourceFavouriteId      # favourite ID at logging time, or null for manual entry
  createdAt
  updatedAt

users/{ownerUid}/dailySummaries/{yyyy-MM-dd}
  proteinTargetGrams
  loggedProteinGrams
  workoutStatus

users/{ownerUid}/familyConnections/{connectionId}
  viewerUid
  status
  permissions
  createdAt
  approvedAt
  revokedAt

familyInvitations/{invitationId}
  ownerUid
  tokenHash
  expiresAt
  status
```

Security note: this is a conceptual schema. Do not expose invitation secrets in readable documents. Prefer callable backend logic or another trusted mechanism for validating, rate-limiting, and consuming invitations. Firestore Security Rules must validate relationship status and permissions. Do not rely on client-side filtering.

## 5. Deployment and distribution

- The Android client is packaged as an APK for installation on each smartphone.
- The same app build is installed on both phones; each person signs in with a separate Firebase Authentication account.
- Firebase Authentication and Cloud Firestore are the cloud backend. Both app installations connect to the same Firebase project.
- A separate VPS, custom backend server, website, or domain is not required for the initial personal-use release.
- Google Play Store publication is optional. Initial distribution will use a privately shared, signed release APK.
- Firebase App Distribution may be used for invited testers during development. Google Play internal/closed testing or public publication can be considered later, but neither is mandatory.
- Normal APK updates must retain the same application ID and signing identity, and use a higher version code.

See [deployment.md](deployment.md) for the detailed workflow and security checklist.

## 6. Recommended project folder structure

```text
FitSync/
├── PRD.md
├── architecture.md
├── rules.md
├── phases.md
├── design.md
├── memory.md
├── README.md
├── .gitignore
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/fitsync/app/
│       │   │   ├── FitSyncApplication.kt
│       │   │   ├── MainActivity.kt
│       │   │   ├── navigation/
│       │   │   │   ├── AppNavHost.kt
│       │   │   │   └── Routes.kt
│       │   │   ├── core/
│       │   │   │   ├── common/
│       │   │   │   ├── designsystem/
│       │   │   │   │   ├── Color.kt
│       │   │   │   │   ├── Type.kt
│       │   │   │   │   ├── Shape.kt
│       │   │   │   │   └── Theme.kt
│       │   │   │   ├── errors/
│       │   │   │   ├── notifications/
│       │   │   │   └── validation/
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   │   ├── database/
│       │   │   │   │   └── datastore/
│       │   │   │   ├── remote/
│       │   │   │   │   └── firebase/
│       │   │   │   ├── mapper/
│       │   │   │   └── repository/
│       │   │   ├── domain/
│       │   │   │   ├── model/
│       │   │   │   ├── repository/
│       │   │   │   └── usecase/
│       │   │   ├── feature/
│       │   │   │   ├── auth/
│       │   │   │   ├── dashboard/
│       │   │   │   ├── workoutplan/
│       │   │   │   ├── exerciselibrary/
│       │   │   │   ├── workoutsession/
│       │   │   │   ├── nutrition/
│       │   │   │   ├── favourites/
│       │   │   │   ├── reminders/
│       │   │   │   └── family/
│       │   │   └── di/
│       │   └── res/
│       │       ├── drawable/
│       │       ├── mipmap/
│       │       └── values/
│       ├── test/
│       │   └── java/com/fitsync/app/
│       └── androidTest/
│           └── java/com/fitsync/app/
├── firebase/
│   ├── firestore.rules
│   ├── firestore.indexes.json
│   └── README.md
└── docs/
    ├── decisions/
    └── screenshots/
```

## 6. Folder and file responsibilities

### Root documentation
- `PRD.md` — what to build, users, requirements, acceptance criteria.
- `architecture.md` — app flow, architecture, technology choices, and file map.
- `rules.md` — engineering standards, security boundaries, AI constraints.
- `phases.md` — implementation milestones and completion criteria.
- `design.md` — design tokens, colors, typography, components, and UI guidance.
- `memory.md` — living project handoff log; initially contains only maintenance instructions.
- `README.md` — setup instructions, prerequisites, build/run commands, and project overview.

### Android entry points
- `FitSyncApplication.kt` — application class, app-wide initialization, dependency injection setup.
- `MainActivity.kt` — Android activity that hosts the Compose application.
- `AndroidManifest.xml` — app declaration, permissions, notification/receiver declarations.

### Navigation
- `AppNavHost.kt` — navigation graph and top-level destinations.
- `Routes.kt` — typed or centralized route definitions.

### Core
- `common/` — reusable extensions and small utilities with no feature-specific business logic.
- `designsystem/` — shared theme, colors, typography, shapes, and reusable UI components.
- `errors/` — app error types and user-safe error mapping.
- `notifications/` — notification channels and reminder scheduling helpers.
- `validation/` — reusable input validation.

### Data
- `local/database/` — Room database, entities, DAOs, migrations, if local persistence is used.
- `local/datastore/` — DataStore preferences.
- `remote/firebase/` — Firebase Auth and Firestore data-source implementations.
- `mapper/` — conversion between remote/local DTOs and domain models.
- `repository/` — repository implementations combining local and remote data.

### Domain
- `model/` — framework-independent business models.
- `repository/` — repository contracts/interfaces.
- `usecase/` — actions such as `GetTodayWorkout`, `SaveWorkoutPlan`, `LogFavouriteFood`, and `GetProteinSummary`.

### Features
Each feature folder should contain its own Compose screens, ViewModels, UI state, and feature-specific components.
- `auth/` — registration, sign-in, sign-out, account recovery.
- `dashboard/` — today's workout, protein summary, and quick actions.
- `workoutplan/` — recurring weekly plan creation and editing.
- `exerciselibrary/` — searchable exercise catalog.
- `workoutsession/` — active workout, sets/reps/weight, completion.
- `nutrition/` — daily food diary and protein totals.
- `favourites/` — saved foods and serving presets.
- `reminders/` — gym reminder settings and scheduling.
- `family/` — invitation, approval, connection management, read-only progress view.

### Firebase
- `firestore.rules` — server-enforced authorization rules.
- `firestore.indexes.json` — required composite indexes.
- `README.md` — Firebase project setup and deployment notes. Never commit service-account private keys.

## 7. Dependency direction

- UI depends on ViewModels and domain use cases.
- ViewModels depend on use cases, not Firebase SDK classes directly.
- Use cases depend on domain repository interfaces.
- Data repositories implement domain repository interfaces.
- Domain models should not depend on Android, Compose, or Firebase classes.

## 8. Important data rules

- Weekly plan is recurring configuration, not a daily record.
- A session is a dated historical event and must preserve the plan snapshot used at the time.
- A favourite food is a reusable template, not a food diary entry.
- A food log is a dated record and stores a protein-value snapshot.
- Family access is a relationship with explicit permissions and revocation.
