package com.example.gymlogapp

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.gymlogapp.api.ApiClient
import com.example.gymlogapp.repository.AuthRepository
import com.example.gymlogapp.repository.WorkoutRepository
import com.example.gymlogapp.repository.TipRepository
import com.example.gymlogapp.utils.Preferences

class GymLogApplication : Application() {
    private val tokenStore by lazy { Preferences(this) }
    private val client by lazy { ApiClient.create() }

    val authRepository by lazy { AuthRepository(client, tokenStore) }
    val workoutRepository by lazy { WorkoutRepository(client, tokenStore) }
    val tipRepository by lazy { TipRepository(client, tokenStore) }

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "workout_reminders",
                getString(R.string.workout_reminder_channel),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}
