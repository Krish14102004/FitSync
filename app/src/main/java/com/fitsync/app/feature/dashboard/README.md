# Home and workout sessions

The Home destination shows today's scheduled workout, allows an owner to start,
save progress, finish, or skip it, and displays recent workout history and
previous exercise performance.

Each saved session retains the immutable workout-plan version/day snapshot.
Actual repetitions, weights, and completed-set markers are stored separately
from planned targets. Session records are owner-scoped in Firestore.

The app loads the newest 100 sessions. If a workout has unsaved edits, use
**Save progress** before leaving the screen. A network failure leaves edits in
the current screen state and offers an error message; retry the save.

See `architecture.md` and `phases.md` for the data model, security boundaries,
and acceptance criteria.
