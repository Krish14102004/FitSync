# Weekly workout plan

The Workout Plan tab combines a seven-day recurring schedule editor with the
exercise library. Each day can be unscheduled, a rest day, or a workout using
an exercise group and per-exercise set, rep, and optional kilogram targets.

Saving creates an immutable plan version under `users/{uid}/workoutPlans/` and
updates the profile pointer in the same Firestore transaction. Pausing and
resuming changes only the profile status. Plan writes require the updated
owner-only rules in `firebase/firestore.rules` to be published.

Workout-session history and snapshots that bind a completed session to its
plan version belong to Phase 3 and are not implemented here. Saving a plan
requires a network connection; a failed save leaves the current draft onscreen.
