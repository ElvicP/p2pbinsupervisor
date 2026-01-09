package com.p2pbinance.supervisor.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)
    private val appPrefs: SharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_CHECK_INTERVAL = "check_interval"
        private const val KEY_ALERT_THRESHOLD = "alert_threshold"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_VIBRATION_ENABLED = "vibration_enabled"
        private const val KEY_MONITORING_ENABLED = "monitoring_enabled"
        private const val KEY_LAST_PRICE = "last_price"
        private const val KEY_LAST_CHECK_TIME = "last_check_time"

        private const val DEFAULT_CHECK_INTERVAL = 3
        private const val DEFAULT_ALERT_THRESHOLD = 2.0f
    }

    var checkInterval: Int
        get() = prefs.getString(KEY_CHECK_INTERVAL, DEFAULT_CHECK_INTERVAL.toString())?.toIntOrNull()
            ?: DEFAULT_CHECK_INTERVAL
        set(value) = prefs.edit().putString(KEY_CHECK_INTERVAL, value.toString()).apply()

    var alertThreshold: Float
        get() = prefs.getString(KEY_ALERT_THRESHOLD, DEFAULT_ALERT_THRESHOLD.toString())?.toFloatOrNull()
            ?: DEFAULT_ALERT_THRESHOLD
        set(value) = prefs.edit().putString(KEY_ALERT_THRESHOLD, value.toString()).apply()

    var soundEnabled: Boolean
        get() = prefs.getBoolean(KEY_SOUND_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_SOUND_ENABLED, value).apply()

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean(KEY_VIBRATION_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_VIBRATION_ENABLED, value).apply()

    var monitoringEnabled: Boolean
        get() = appPrefs.getBoolean(KEY_MONITORING_ENABLED, false)
        set(value) = appPrefs.edit().putBoolean(KEY_MONITORING_ENABLED, value).apply()

    var lastPrice: Double
        get() = appPrefs.getString(KEY_LAST_PRICE, "0")?.toDoubleOrNull() ?: 0.0
        set(value) = appPrefs.edit().putString(KEY_LAST_PRICE, value.toString()).apply()

    var lastCheckTime: Long
        get() = appPrefs.getLong(KEY_LAST_CHECK_TIME, 0)
        set(value) = appPrefs.edit().putLong(KEY_LAST_CHECK_TIME, value).apply()

    fun registerChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
    }
}
