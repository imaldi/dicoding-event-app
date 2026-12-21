package com.imaldi.dicoding_event_app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.imaldi.dicoding_event_app.data.local.datastore.SettingPreferences
import com.imaldi.dicoding_event_app.data.repository.EventRepository
import com.imaldi.dicoding_event_app.di.Injection
import com.imaldi.dicoding_event_app.ui.common.FinishedViewModel
import com.imaldi.dicoding_event_app.ui.common.UpcomingViewModel
import com.imaldi.dicoding_event_app.ui.detail.DetailViewModel
import com.imaldi.dicoding_event_app.ui.favorite.FavoriteViewModel
import com.imaldi.dicoding_event_app.ui.home.HomeViewModel
import com.imaldi.dicoding_event_app.ui.setting.SettingViewModel

class ViewModelFactory private constructor(
    private val repository: EventRepository,
    private val settingPreferences: SettingPreferences
) : ViewModelProvider.NewInstanceFactory() {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(repository) as T
            }
            modelClass.isAssignableFrom(UpcomingViewModel::class.java) -> {
                UpcomingViewModel(repository) as T
            }
            modelClass.isAssignableFrom(FinishedViewModel::class.java) -> {
                FinishedViewModel(repository) as T
            }
            modelClass.isAssignableFrom(DetailViewModel::class.java) -> {
                DetailViewModel(repository) as T
            }
            modelClass.isAssignableFrom(FavoriteViewModel::class.java) -> {
                FavoriteViewModel(repository) as T
            }
            modelClass.isAssignableFrom(SettingViewModel::class.java) -> {
                SettingViewModel(settingPreferences) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    companion object {
        @Volatile
        private var instance: ViewModelFactory? = null

        fun getInstance(context: Context): ViewModelFactory =
            instance ?: synchronized(this) {
                instance ?: ViewModelFactory(
                    Injection.provideRepository(context),
                    Injection.provideSettingPreferences(context)
                ).also { instance = it }
            }
    }
}
