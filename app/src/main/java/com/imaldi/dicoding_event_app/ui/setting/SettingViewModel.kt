package com.imaldi.dicoding_event_app.ui.setting

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.imaldi.dicoding_event_app.data.local.datastore.SettingPreferences
import kotlinx.coroutines.launch

class SettingViewModel(
    private val preferences: SettingPreferences
) : ViewModel() {

    fun getThemeSetting(): LiveData<Boolean> = preferences.getThemeSetting().asLiveData()

    fun saveThemeSetting(isDarkModeActive: Boolean) {
        viewModelScope.launch {
            preferences.saveThemeSetting(isDarkModeActive)
        }
    }

    fun getDailyReminderSetting(): LiveData<Boolean> =
        preferences.getDailyReminderSetting().asLiveData()

    fun saveDailyReminderSetting(isReminderActive: Boolean) {
        viewModelScope.launch {
            preferences.saveDailyReminderSetting(isReminderActive)
        }
    }
}
