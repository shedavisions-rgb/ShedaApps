package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.CyclePhase
import com.example.data.model.UserSettings

object NotificationHelper {

    const val CHANNEL_ID = "aura_cycle_reminders"
    const val CHANNEL_NAME = "Cycle & Health Reminders"
    const val CHANNEL_DESC = "Notifications for period predictions, fertile window, and daily health tips"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
                enableVibration(true)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun sendPeriodApproachingNotification(context: Context, daysLeft: Int) {
        createNotificationChannel(context)
        if (!hasNotificationPermission(context)) return

        val title = if (daysLeft <= 1) "🌸 Period Expected Tomorrow" else "🌸 Period Expected in $daysLeft Days"
        val message = "Your period is predicted to start soon. Stay warm, stay hydrated, and have your supplies ready."

        showNotification(context, 1001, title, message)
    }

    fun sendPhaseTipNotification(context: Context, phase: CyclePhase, tipTitle: String, tipSummary: String) {
        createNotificationChannel(context)
        if (!hasNotificationPermission(context)) return

        val phaseEmoji = when (phase) {
            CyclePhase.MENSTRUAL -> "🌺"
            CyclePhase.FOLLICULAR -> "🌱"
            CyclePhase.OVULATORY -> "✨"
            CyclePhase.LUTEAL -> "🌙"
        }

        val title = "$phaseEmoji ${phase.title}: $tipTitle"
        showNotification(context, 1002, title, tipSummary)
    }

    fun sendDailyLogReminderNotification(context: Context) {
        createNotificationChannel(context)
        if (!hasNotificationPermission(context)) return

        val title = "🌙 Evening Wellness Check-in"
        val message = "Take 30 seconds to log today's mood, symptoms, and water intake."

        showNotification(context, 1003, title, message)
    }

    fun sendFertileWindowNotification(context: Context, isPeak: Boolean) {
        createNotificationChannel(context)
        if (!hasNotificationPermission(context)) return

        val title = if (isPeak) "✨ Peak Fertility Today" else "🌿 Fertile Window Active"
        val message = if (isPeak) {
            "Today is your estimated ovulation day. Highest chance of conception."
        } else {
            "You are in your fertile window. Hormones and energy are elevated."
        }

        showNotification(context, 1004, title, message)
    }

    fun sendTestNotification(context: Context, phase: CyclePhase) {
        createNotificationChannel(context)
        if (!hasNotificationPermission(context)) return

        val title = "🌸 Aura Cycle: Test Reminder Active"
        val message = "Cycle tracking notifications are active! You will receive timely alerts for your next period and daily ${phase.title} tips."

        showNotification(context, 9999, title, message)
    }

    private fun showNotification(context: Context, notificationId: Int, title: String, message: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.app_icon_fg)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            val manager = NotificationManagerCompat.from(context)
            manager.notify(notificationId, builder.build())
        } catch (_: SecurityException) {
            // Permission not granted
        }
    }
}
