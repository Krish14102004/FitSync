# FitSync — Product Requirements Document

> Status: Initial project specification  
> Platform: Android only  
> Primary stack: Kotlin, Jetpack Compose, Firebase  
> Product name: FitSync

## 1. Product overview

FitSync is an Android fitness, workout-planning, nutrition-tracking, and family-accountability application. It helps an individual maintain a recurring gym routine, record exercise performance, track daily protein intake from logged foods, and share selected progress with an approved family member.

The workout plan is configured once and repeats on its assigned days until the owner edits it. Daily workout records are separate from the recurring plan so that changing a plan does not rewrite historical workout data.

## 2. Target users

### Primary user — Fitness tracker owner
- Creates and maintains a weekly workout schedule.
- Sees the planned muscle groups and exercises for the current day.
- Records sets, reps, weights, and workout completion.
- Logs food and tracks estimated daily protein intake.
- Saves frequently consumed foods as favourites for quick logging.
- Sets gym reminders.
- Controls whether an approved family member can view progress.

### Secondary user — Family progress viewer
- Uses the same FitSync Android application.
- Signs in with their own account.
- Opens the Family Progress Check area.
- Requests or accepts an owner-approved connection.
- Has read-only access to the owner's explicitly shared progress.
- Cannot edit workouts, food logs, targets, profile, or plans.

## 3. Product goals

1. Make recurring workout planning simple: configure the weekly schedule once and reuse it until edited.
2. Make daily protein logging fast through favourite foods and serving presets.
3. Keep workout and nutrition records synchronized across devices.
4. Give the owner control over family sharing and revoke access at any time.
5. Provide clear reminders for scheduled gym days.
6. Keep the first release focused and avoid making optional features prerequisites.

## 4. Core features

### 4.1 Authentication and profiles
- Register and sign in using Firebase Authentication.
- Each person has an individual account.
- Store profile details and fitness settings.
- Support sign-out and account recovery through supported Firebase flows.
- Determine the user's role and permissions from trusted backend data, not a client-side toggle.

### 4.2 Recurring weekly workout plan
- Owner creates a weekly plan by selecting days and one or two muscle groups for each workout day (for example, Chest + Arms on Monday).
- Example: Monday Chest, Tuesday Back, Wednesday Rest, Thursday Shoulders, Friday Legs, Saturday Arms, Sunday Rest.
- The plan persists and automatically appears on the relevant day each week.
- The plan remains active until the owner edits, pauses, or replaces it.
- Allow multiple exercises per muscle group, with configurable sets, rep targets, and optional target weights.
- Editing the plan affects future scheduled workouts only.
- Preserve historical workout sessions and the plan snapshot used by each session.
- Support rest days and an unscheduled day state.

### 4.3 Daily workout execution
- Show today's planned muscle groups and exercises.
- Allow the owner to record completed sets, reps, and weight.
- Allow exercises or sets to be marked complete.
- Mark the session complete, partially complete, skipped, or not started.
- Store actual performance separately from planned targets.
- Show previous performance for an exercise where available.

### 4.4 Exercise library
- Organize exercises by muscle group, including chest, back, shoulders, arms, legs, and core.
- Include exercise name, primary muscle group, equipment, instructions, and optional media reference.
- Provide sensible starter exercise suggestions.
- Exercise suggestions are informational, not medical advice or a substitute for coaching.
- The owner can choose and edit exercises in their plan.

### 4.5 Food and protein tracking
- Owner sets a daily protein target.
- Owner logs food items with serving quantity and protein value.
- Calculate daily logged protein as the sum of confirmed food entries.
- Show consumed, target, and remaining protein.
- Clearly label the result as logged/estimated intake, not verified consumption.
- Permit correction or deletion of a food log entry.

### 4.6 Favourite foods and quick logging
- Owner can save a food as a favourite.
- A favourite includes a display name, default serving amount, unit, and protein per serving (or per 100 g where appropriate).
- Owner can create multiple serving presets for a food if useful.
- Quick logging adds a selected favourite to today's food diary.
- The owner can change the quantity before saving.
- Favourites are reusable templates; each daily food log is an independent snapshot.
- Editing a favourite later must not silently alter past food entries.

### 4.7 Gym reminders
- Owner can enable reminders for scheduled gym days.
- Reminder time can be configured.
- Reminders should reflect the current recurring workout plan.
- If a workout day is edited, future reminders should follow the updated plan.
- Provide notification permission handling and a clear explanation if permission is denied.
- Rest days should not generate gym reminders unless the owner explicitly configures one.

### 4.8 Family Progress Check
- Family viewer signs into the same Android app with their own account.
- A Family Progress Check entry is available in the app.
- Owner initiates or approves a connection using a secure invitation/approval flow.
- Family viewer receives read-only access to the owner's shared progress.
- Shared information may include workout schedule, workout completion, protein target and logged intake, weight history, and weekly summaries, subject to owner-controlled sharing settings.
- Family viewer cannot write to the owner's records.
- Owner can revoke access immediately.
- Show connection state: pending, accepted, revoked, or expired.
- Never expose another user's data merely because an account knows an email address or user ID.

## 5. Optional / deferred features

These are not required for the initial core release:
- AI food photo recognition and portion estimation.
- Barcode scanning.
- Exercise demonstration videos.
- Advanced AI workout recommendations.
- Wearable integration.
- Body measurement and progress-photo tracking.
- Advanced analytics beyond basic weekly summaries.
- Web dashboard or iOS application.

Do not make optional features dependencies of core flows.

## 6. Main user flows

### Owner setup
1. Register/sign in.
2. Complete basic profile and set protein target.
3. Create the weekly workout plan.
4. Add exercises to each workout day.
5. Configure gym reminders.
6. Add frequently consumed foods to favourites.

### Daily workout
1. Open dashboard.
2. See today's scheduled muscle groups and exercises.
3. Start workout.
4. Record sets, reps, and weights.
5. Finish or mark the session appropriately.

### Daily food logging
1. Open food tracker.
2. Select a favourite food.
3. Confirm or adjust serving quantity.
4. Save the food entry.
5. View updated daily protein total and remaining target.

### Family connection
1. Owner opens Family Progress Check and creates an invitation.
2. Family member signs into FitSync using their own account.
3. Family member accepts/enters the invitation.
4. Owner approves the request.
5. Family member sees only the shared read-only dashboard.
6. Owner can revoke the connection.

## 7. Non-functional requirements

- Android-first, native application.
- Cloud synchronization across devices.
- Secure authentication and per-user data isolation.
- Firestore Security Rules must enforce ownership and viewer permissions.
- Handle offline/poor-network states gracefully; show sync status where relevant.
- Validate user input and prevent negative or impossible quantities.
- Use accessible contrast, scalable text, and touch targets.
- Avoid storing secrets or privileged credentials in the Android client.
- Keep historical records stable when plans or favourites are edited.

## 8. MVP acceptance criteria

- A user can create and sign in to an account.
- A weekly workout plan can be created once and appears on the correct days in subsequent weeks.
- The plan continues until edited; edits do not overwrite historical sessions.
- A user can record workout completion and exercise performance.
- A user can create favourite foods and log them with adjustable serving quantities.
- Daily logged protein totals and remaining target update correctly.
- Gym reminders can be configured for scheduled workout days.
- A second account can be connected through an owner-approved flow.
- The connected family account can view authorized progress but cannot modify owner data.
- Owner can revoke family access.
- Core screens handle loading, empty, error, offline, and permission-denied states.

## 9. Out of scope for MVP

- Medical diagnosis or treatment.
- Guaranteed accuracy of food recognition or protein estimates.
- Automatic proof that a workout or meal actually occurred.
- Public social network, leaderboards, or unrestricted sharing.
- Payment/subscription system.
