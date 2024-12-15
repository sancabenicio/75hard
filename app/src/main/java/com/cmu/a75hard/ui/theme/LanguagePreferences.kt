// LanguagePreferences.kt
package com.cmu.a75hard.utils

import android.content.Context
import android.content.SharedPreferences

class LanguagePreferences(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    fun saveLanguagePreference(languageCode: String) {
        sharedPreferences.edit().putString("language", languageCode).apply()
    }

    fun getLanguagePreference(): String {
        return sharedPreferences.getString("language", "en") ?: "en"
    }
}
