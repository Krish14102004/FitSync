# Weekly workout plan

The Workout Plan tab combines a seven-day recurring schedule editor with the
exercise library. Each day can be unscheduled, a rest day, or a workout using one or two
muscle groups and per-exercise set, rep, and optional kilogram targets.
Exercises are filtered by the selected groups, so a paired day such as Chest
and Arms can include exercises for both.

Saving creates an immutable plan version under `users/{uid}/workoutPlans/` and
updates the profile pointer in the same Firestore transaction. Pausing and
resuming changes only the profile status. Plan writes require the updated
owner-only rules in `firebase/firestore.rules` to be published.

Older plans with one `muscleGroup` remain readable. Paired groups are stored
as an additive `additionalMuscleGroups` field, so previously saved plans and
historical session snapshots do not need migration. Saving a plan requires a
network connection; a failed save leaves the current draft onscreen.
