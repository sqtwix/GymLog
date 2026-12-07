package com.example.gymlogapp.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.gymlogapp.model.TrainResponse
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object WorkoutReminderScheduler {
    fun schedule(context: Context, workouts: List<TrainResponse>) {
        workouts.forEach { workout ->
            val triggerAt = reminderTimeMillis(workout.date)
            if (workout.completed || triggerAt == null || triggerAt <= System.currentTimeMillis()) {
                cancel(context, workout.id)
            } else {
                preferences(context).edit()
                    .putString(dateKey(workout.id), workout.date.take(10))
                    .apply()
                setAlarm(context, workout.id, triggerAt)
            }
        }
    }

    fun cancel(context: Context, workoutId: Long) {
        preferences(context).edit().remove(dateKey(workoutId)).apply()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent(context, workoutId))
    }

    fun restoreSaved(context: Context) {
        val savedDates = preferences(context).all
            .filterKeys { it.startsWith(DATE_KEY_PREFIX) }
            .mapNotNull { (key, value) ->
                val id = key.removePrefix(DATE_KEY_PREFIX).toLongOrNull()
                val date = value as? String
                if (id != null && date != null) id to date else null
            }

        savedDates.forEach { (workoutId, date) ->
            val triggerAt = reminderTimeMillis(date)
            if (triggerAt == null || triggerAt <= System.currentTimeMillis()) {
                cancel(context, workoutId)
            } else {
                setAlarm(context, workoutId, triggerAt)
            }
        }
    }

    private fun setAlarm(context: Context, workoutId: Long, triggerAt: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val alarmIntent = pendingIntent(context, workoutId)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, alarmIntent)
        } else {
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, alarmIntent)
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, alarmIntent)
            }
        }
    }

    private fun pendingIntent(context: Context, workoutId: Long): PendingIntent {
        val intent = Intent(context, WorkoutReminderReceiver::class.java)
            .putExtra(WorkoutReminderReceiver.EXTRA_WORKOUT_ID, workoutId)
        return PendingIntent.getBroadcast(
            context,
            workoutId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun reminderTimeMillis(workoutDate: String): Long? {
        val date = runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
                isLenient = false
                timeZone = TimeZone.getDefault()
            }.parse(workoutDate.take(10))
        }.getOrNull() ?: return null

        return Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, REMINDER_HOUR)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun preferences(context: Context) = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    private fun dateKey(workoutId: Long) = DATE_KEY_PREFIX + workoutId

    private const val PREFERENCES_NAME = "workout_reminder_dates"
    private const val DATE_KEY_PREFIX = "workout_date_"
    private const val REMINDER_HOUR = 9
}
