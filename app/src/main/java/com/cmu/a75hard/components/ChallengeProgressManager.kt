package com.cmu.a75hard.components

import android.content.Context
import android.content.SharedPreferences

class ChallengeProgressManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("challenge_prefs", Context.MODE_PRIVATE)

    var currentDay: Int
        get() = prefs.getInt("current_day", 1)
        set(value) = prefs.edit().putInt("current_day", value).apply()

    var startDate: Long
        get() = prefs.getLong("start_date", System.currentTimeMillis())
        set(value) = prefs.edit().putLong("start_date", value).apply()

    fun isChallengeStarted(): Boolean {
        return prefs.contains("start_date")
    }

    fun resetProgress() {
        prefs.edit().clear().apply()
        currentDay = 1
        startDate = System.currentTimeMillis()
    }
}
