package com.example.notifications

import android.Manifest
import android.app.AlarmManager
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
import com.example.data.ThemePreferencesRepository
import java.util.Calendar
import java.util.TimeZone

object LocalReminderScheduler {

    const val CHANNEL_ID = "stylishkit_local_reminder_channel"
    const val NOTIFICATION_ID = 19001
    const val EXTRA_OPEN_TAB = "extra_open_tab"
    const val TAB_VALUE_STYLE_FONT = "style_font"

    private const val ALARM_REQUEST_CODE = 19002
    private const val CONTENT_INTENT_REQUEST_CODE = 19003
    private const val INTERVAL_DAYS = 3
    private const val TARGET_HOUR_WIB = 19
    private const val TARGET_MINUTE_WIB = 0
    private val WIB_TIMEZONE: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")

    const val MESSAGE_1 = "Eh, udah lama gak ganti bio. Ganti yuk, ada style baru nih! ✨"
    const val MESSAGE_2 = "Ada style aesthetic baru nih. Yuk cobain!"

    fun resolveMessage(index: Int): String {
        return if (index % 2 == 0) MESSAGE_1 else MESSAGE_2
    }

    /**
     * Computes the next trigger timestamp: 3 days from [nowMillis] at 19:00:00 WIB (Asia/Jakarta).
     */
    fun calculateNextTriggerMillis(
        nowMillis: Long = System.currentTimeMillis(),
        daysInterval: Int = INTERVAL_DAYS,
    ): Long {
        val calendar = Calendar.getInstance(WIB_TIMEZONE).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, daysInterval)
            set(Calendar.HOUR_OF_DAY, TARGET_HOUR_WIB)
            set(Calendar.MINUTE, TARGET_MINUTE_WIB)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    fun ensureScheduled(context: Context) {
        val appContext = context.applicationContext
        val repo = ThemePreferencesRepository(appContext)
        if (!repo.notificationsEnabledFlow.value) {
            cancelAll(appContext)
            return
        }
        val now = System.currentTimeMillis()
        val storedNext = repo.getNextNotificationAtMillis()
        val triggerAt = if (storedNext > now) storedNext else calculateNextTriggerMillis(now)
        repo.setNextNotificationAtMillis(triggerAt)
        scheduleAlarmAt(appContext, triggerAt)
    }

    fun scheduleNextFromNow(context: Context) {
        val appContext = context.applicationContext
        val repo = ThemePreferencesRepository(appContext)
        if (!repo.notificationsEnabledFlow.value) {
            cancelAll(appContext)
            return
        }
        val triggerAt = calculateNextTriggerMillis(System.currentTimeMillis())
        repo.setNextNotificationAtMillis(triggerAt)
        scheduleAlarmAt(appContext, triggerAt)
    }

    fun cancelAll(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val pendingIntent = buildAlarmPendingIntent(appContext, PendingIntent.FLAG_NO_CREATE)
        if (pendingIntent != null) {
            alarmManager?.cancel(pendingIntent)
            pendingIntent.cancel()
        }
        ThemePreferencesRepository(appContext).clearNextNotificationAtMillis()
        NotificationManagerCompat.from(appContext).cancel(NOTIFICATION_ID)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showAlternatingReminderNotification(context: Context) {
        val appContext = context.applicationContext
        val repo = ThemePreferencesRepository(appContext)
        if (!repo.notificationsEnabledFlow.value) {
            cancelAll(appContext)
            return
        }

        if (!hasNotificationPermission(appContext)) {
            return
        }

        ensureNotificationChannel(appContext)

        val messageIndex = repo.consumeAndFlipNotificationMessageIndex()
        val messageText = resolveMessage(messageIndex)

        val openIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_TAB, TAB_VALUE_STYLE_FONT)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            appContext,
            CONTENT_INTENT_REQUEST_CODE,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(appContext.getString(R.string.app_name))
            .setContentText(messageText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(messageText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked at OS level
        }
    }

    private fun scheduleAlarmAt(context: Context, triggerAtMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildAlarmPendingIntent(context, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent,
        )
    }

    private fun buildAlarmPendingIntent(context: Context, flags: Int): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            flags or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }
}
