package com.fitsync.app.core.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import com.fitsync.app.MainActivity
import com.fitsync.app.R

internal const val GYM_REMINDER_CHANNEL_ID = "gym_reminders"
private const val GYM_REMINDER_LOG_TAG = "FitSyncReminder"

fun Context.canPostGymReminderNotifications(): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        return false
    }
    val notificationManager = getSystemService(NotificationManager::class.java)
    return notificationManager.areNotificationsEnabled() &&
        notificationManager.getNotificationChannel(GYM_REMINDER_CHANNEL_ID)?.importance !=
        NotificationManager.IMPORTANCE_NONE
}

fun Context.openGymReminderNotificationSettings() {
    startActivity(
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}

internal fun showGymReminderNotification(
    context: Context,
    uid: String,
    dayName: String,
    expectedDate: String,
) {
    val notificationManager = context.getSystemService(NotificationManager::class.java)
    notificationManager.createNotificationChannel(
        NotificationChannel(
            GYM_REMINDER_CHANNEL_ID,
            context.getString(R.string.gym_reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.gym_reminder_channel_description)
        },
    )
    val pendingIntent = PendingIntent.getActivity(
        context,
        uid.hashCode(),
        Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    val notification = Notification.Builder(context, GYM_REMINDER_CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_stat_gym_reminder)
        .setContentTitle(context.getString(R.string.gym_reminder_notification_title))
        .setContentText(context.getString(R.string.gym_reminder_notification_message, dayName))
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()
    try {
        notificationManager.notify("$uid-$expectedDate".hashCode(), notification)
    } catch (exception: SecurityException) {
        Log.w(GYM_REMINDER_LOG_TAG, "Notification permission is unavailable.", exception)
    }
}
