# Gym reminders

The weekly-plan screen stores per-account reminder preferences locally in Preferences DataStore. WorkManager schedules a one-time request for each workout day in the active plan and schedules the following week after delivery. Rest and unscheduled days are excluded; pausing a plan cancels its pending reminders. Saving a new plan version, changing the plan status, changing the reminder time, or disabling reminders rebuilds/cancels pending work.

Android 13+ notification permission is requested only when the user enables reminders. If notifications are denied or disabled in system settings, the app leaves reminders off and offers the app notification settings screen. The notification channel is created when a reminder is delivered.

WorkManager persists its work across app restarts and device reboots. Delivery is intentionally deferrable and may be delayed by battery restrictions; FitSync does not request exact-alarm access. Settings and scheduled work remain on-device and are not written to Firestore.

Focused schedule-calculation tests are in `app/src/test/java/com/fitsync/app/domain/validation/GymReminderScheduleCalculatorTest.kt`.
