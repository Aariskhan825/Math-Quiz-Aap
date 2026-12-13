package com.mathquiz.rewards.data.local

import android.content.Context
import android.content.SharedPreferences
import com.mathquiz.rewards.BuildConfig

class TokenManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("math_quiz_rewards_prefs", Context.MODE_PRIVATE)

    var userToken: String?
        get() = prefs.getString(KEY_USER_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_USER_TOKEN, value).apply()

    var adminToken: String?
        get() = prefs.getString(KEY_ADMIN_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_ADMIN_TOKEN, value).apply()

    var serverUrl: String
        get() = normalizeUrl(prefs.getString(KEY_SERVER_URL, BuildConfig.DEFAULT_BASE_URL) ?: BuildConfig.DEFAULT_BASE_URL)
        set(value) = prefs.edit().putString(KEY_SERVER_URL, normalizeUrl(value)).apply()

    fun clearUserSession() {
        prefs.edit().remove(KEY_USER_TOKEN).apply()
    }

    fun clearAdminSession() {
        prefs.edit().remove(KEY_ADMIN_TOKEN).apply()
    }

    companion object {
        private const val KEY_USER_TOKEN = "user_token"
        private const val KEY_ADMIN_TOKEN = "admin_token"
        private const val KEY_SERVER_URL = "server_url"

        fun normalizeUrl(raw: String): String {
            val trimmed = raw.trim().ifEmpty { BuildConfig.DEFAULT_BASE_URL }
            val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                trimmed
            } else {
                "http://$trimmed"
            }
            return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
        }
    }
}
