package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.PreferencesRepository
import com.example.i18n.AppLanguage
import com.example.i18n.AppThemeMode
import com.example.notifications.StudyReminderNotifier
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppPreferencesViewModel @JvmOverloads constructor(
    application: Application,
    private val prefsRepo: PreferencesRepository = PreferencesRepository(application)
) : AndroidViewModel(application) {

    val preferences: StateFlow<AppPreferences> = prefsRepo.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = AppPreferences()
        )

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            prefsRepo.setThemeMode(mode)
        }
    }

    fun setOnboardingCompleted(done: Boolean) {
        viewModelScope.launch {
            prefsRepo.setOnboardingCompleted(done)
        }
    }

    fun updateNotifications(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            prefsRepo.setNotificationSettings(enabled, hour, minute)
            StudyReminderNotifier.scheduleDailyReminder(getApplication(), enabled, hour, minute)
        }
    }
}
