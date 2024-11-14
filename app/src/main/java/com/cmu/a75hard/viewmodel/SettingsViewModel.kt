package com.cmu.a75hard.viewmodel


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cmu.a75hard.preferences.ThemePreferences
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val themePreferences = ThemePreferences(application)

    val isDarkTheme = themePreferences.isDarkTheme

    fun setTheme(isDarkTheme: Boolean) {
        viewModelScope.launch {
            themePreferences.saveThemePreference(isDarkTheme)
        }
    }
}
