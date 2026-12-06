package com.example.gymlogapp.notification

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.gymlogapp.model.TrainResponse
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object WorkoutReminderScheduler {
    fun cancel(context: Context, workoutId: Long) {
        WorkManager.getInstance(context.applicationContext)
            .cancelUniqueWork(WORK_NAME_PREFIX + workoutId)
    }

    fun schedule(context: Context, workouts: List<TrainResponse>) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        workouts.forEach { workout ->
            val workName = WORK_NAME_PREFIX + workout.id
            val reminderTime = reminderTimeMillis(workout.date)

            if (workout.completed || reminderTime == null || reminderTime <= System.currentTimeMillis()) {
                workManager.cancelUniqueWork(workName)
            } else {
                val delay = reminderTime - System.currentTimeMillis()
                val request = OneTimeWorkRequestBuilder<WorkoutReminderWorker>()
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .setInputData(
                        Data.Builder()
                            .putLong(WorkoutReminderWorker.KEY_WORKOUT_ID, workout.id)
                            .build()
                    )
                    .build()

                workManager.enqueueUniqueWork(workName, ExistingWorkPolicy.REPLACE, request)
            }
        }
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
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private const val WORK_NAME_PREFIX = "workout_reminder_"
}
