package com.baverika.r_watch.data.config

import android.content.Context
import android.content.SharedPreferences

object AppConfig {
    private const val PREFS_NAME = "rwatch_config_prefs"
    private const val KEY_TMDB_API_KEY = "tmdb_api_key"

    // Default fallback read-only TMDB API key placeholder or system key if configured
    private var runtimeApiKey: String? = null

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        runtimeApiKey = prefs.getString(KEY_TMDB_API_KEY, null)
    }

    fun getTmdbApiKey(): String {
        val keyFromPrefs = runtimeApiKey
        if (!keyFromPrefs.isNullOrBlank()) {
            return keyFromPrefs
        }
        val envKey = System.getenv("TMDB_API_KEY")
        if (!envKey.isNullOrBlank()) {
            return envKey
        }
        return ""
    }

    fun setTmdbApiKey(context: Context, key: String) {
        runtimeApiKey = key
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_TMDB_API_KEY, key.trim()).apply()
    }

    fun isTmdbConfigured(): Boolean {
        return getTmdbApiKey().isNotBlank()
    }
}
