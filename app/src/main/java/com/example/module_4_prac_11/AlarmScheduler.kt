package com.example.module_4_prac_11

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "pill_reminder_prefs"
        private const val KEY_ALARM_ENABLED = "alarm_enabled"
        private const val KEY_ALARM_TIME = "alarm_time"
        private const val ALARM_REQUEST_CODE = 1001
        private const val TARGET_HOUR = 20  // 20:00
        private const val TARGET_MINUTE = 0
    }

    private fun createPendingIntent(): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.module_4_prac_11.PILL_REMINDER"
        }

        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun calculateNextAlarmTime(): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, TARGET_HOUR)
            set(Calendar.MINUTE, TARGET_MINUTE)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        return calendar.timeInMillis
    }

    fun isAlarmToday(): Boolean {
        val alarmTime = calculateNextAlarmTime()
        val alarmCalendar = Calendar.getInstance().apply { timeInMillis = alarmTime }
        val todayCalendar = Calendar.getInstance()

        return alarmCalendar.get(Calendar.DAY_OF_YEAR) == todayCalendar.get(Calendar.DAY_OF_YEAR) &&
                alarmCalendar.get(Calendar.YEAR) == todayCalendar.get(Calendar.YEAR)
    }

    fun scheduleAlarm(): Long {
        val triggerTime = calculateNextAlarmTime()
        val pendingIntent = createPendingIntent()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        }

        prefs.edit()
            .putBoolean(KEY_ALARM_ENABLED, true)
            .putLong(KEY_ALARM_TIME, triggerTime)
            .apply()

        return triggerTime
    }

    fun cancelAlarm() {
        val pendingIntent = createPendingIntent()
        alarmManager.cancel(pendingIntent)

        prefs.edit()
            .putBoolean(KEY_ALARM_ENABLED, false)
            .remove(KEY_ALARM_TIME)
            .apply()
    }

    fun isAlarmEnabled(): Boolean {
        return prefs.getBoolean(KEY_ALARM_ENABLED, false)
    }

    fun getScheduledAlarmTime(): Long? {
        return if (isAlarmEnabled()) {
            prefs.getLong(KEY_ALARM_TIME, 0).takeIf { it > 0 }
        } else null
    }
}
