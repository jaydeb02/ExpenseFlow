package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("expenseflow_settings", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PROFILE_NAME = "profile_name"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_FIRST_DAY_OF_WEEK = "first_day_of_week"
        private const val KEY_THEME_MODE = "theme_mode" // "SYSTEM", "LIGHT", "DARK"
        private const val KEY_THEME_ACCENT = "theme_accent" // "EMERALD", "COSMIC_SLATE", "LAVENDER", "SUNSET_CORAL"
        private const val KEY_APP_LOCK_ENABLED = "app_lock_enabled"
        private const val KEY_APP_LOCK_PIN = "app_lock_pin"
        private const val KEY_NOTIF_QUICK_ADD = "notif_quick_add"
        private const val KEY_NOTIF_DAILY_SUMMARY = "notif_daily_summary"
        private const val KEY_SHOW_SAVINGS = "show_savings"
        private const val KEY_AMOLED_BLACK = "amoled_black"
        private const val KEY_DYNAMIC_THEME = "dynamic_theme"
    }

    var profileName: String
        get() = prefs.getString(KEY_PROFILE_NAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PROFILE_NAME, value).apply()

    var onboardingCompleted: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, value).apply()

    var firstDayOfWeek: Int
        get() = prefs.getInt(KEY_FIRST_DAY_OF_WEEK, Calendar.MONDAY)
        set(value) = prefs.edit().putInt(KEY_FIRST_DAY_OF_WEEK, value).apply()

    var themeMode: String
        get() = prefs.getString(KEY_THEME_MODE, "SYSTEM") ?: "SYSTEM"
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value).apply()

    var themeAccent: String
        get() = prefs.getString(KEY_THEME_ACCENT, "EMERALD") ?: "EMERALD"
        set(value) = prefs.edit().putString(KEY_THEME_ACCENT, value).apply()

    var appLockEnabled: Boolean
        get() = prefs.getBoolean(KEY_APP_LOCK_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_APP_LOCK_ENABLED, value).apply()

    var appLockPin: String?
        get() = prefs.getString(KEY_APP_LOCK_PIN, null)
        set(value) = prefs.edit().putString(KEY_APP_LOCK_PIN, value).apply()

    var notificationQuickAddEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_QUICK_ADD, false)
        set(value) = prefs.edit().putBoolean(KEY_NOTIF_QUICK_ADD, value).apply()

    var notificationDailySummaryEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_DAILY_SUMMARY, false)
        set(value) = prefs.edit().putBoolean(KEY_NOTIF_DAILY_SUMMARY, value).apply()

    var showSavings: Boolean
        get() = prefs.getBoolean(KEY_SHOW_SAVINGS, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_SAVINGS, value).apply()

    var amoledBlack: Boolean
        get() = prefs.getBoolean(KEY_AMOLED_BLACK, false)
        set(value) = prefs.edit().putBoolean(KEY_AMOLED_BLACK, value).apply()

    var dynamicTheme: Boolean
        get() = prefs.getBoolean(KEY_DYNAMIC_THEME, false)
        set(value) = prefs.edit().putBoolean(KEY_DYNAMIC_THEME, value).apply()
}
