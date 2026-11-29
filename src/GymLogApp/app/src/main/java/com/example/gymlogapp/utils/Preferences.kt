package com.example.gymlogapp.utils

import android.content.Context

class Preferences(context: Context) : TokenStore {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    override fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    override fun getToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }

    override fun clearToken() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_USERNAME)
            .apply()
    }

    override fun saveUsername(username: String) {
        prefs.edit().putString(KEY_USERNAME, username).apply()
    }

    override fun getUsername(): String? {
        return prefs.getString(KEY_USERNAME, null)
    }

    private companion object {
        const val PREFS_NAME = "gymlog_prefs"
        const val KEY_TOKEN = "jwt_token"
        const val KEY_USERNAME = "username"
    }
}
