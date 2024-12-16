package com.cmu.a75hard.components

import android.content.Context
import android.content.SharedPreferences
import com.cmu.a75hard.model.DayData.DayDataDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ChallengeProgressManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("challenge_prefs", Context.MODE_PRIVATE)
    private val notificationPrefs: SharedPreferences = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)

    // Progresso do desafio
    var currentDay: Int
        get() = prefs.getInt("current_day", 1)
        set(value) = prefs.edit().putInt("current_day", value).apply()

    var startDate: Long
        get() = prefs.getLong("start_date", System.currentTimeMillis())
        set(value) = prefs.edit().putLong("start_date", value).apply()

    // Estado do desafio
    fun isChallengeStarted(): Boolean {
        return prefs.contains("start_date")
    }

    fun resetProgress() {
        prefs.edit().clear().apply()
        currentDay = 1
        startDate = System.currentTimeMillis()
    }

    // Notificações
    var isNotificationsEnabled: Boolean
        get() = notificationPrefs.getBoolean("notifications_enabled", false)
        set(enabled) = notificationPrefs.edit().putBoolean("notifications_enabled", enabled).apply()

    /**
     * Sincroniza o dia atual com base nos dados armazenados no banco local.
     * Calcula o último dia completado e ajusta o `currentDay` para o próximo dia.
     */
    suspend fun syncCurrentDayWithDatabase(userId: Int, dayDataDao: DayDataDao) {
        withContext(Dispatchers.IO) {
            val lastCompletedDay = dayDataDao.getLastCompletedDay(userId) ?: 0
            currentDay = lastCompletedDay + 1
            println("DEBUG: Synced current day with database. Last completed day: $lastCompletedDay, Current day: $currentDay")
        }
    }
}
