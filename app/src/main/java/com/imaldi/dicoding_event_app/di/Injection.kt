package com.imaldi.dicoding_event_app.di

import android.content.Context
import com.imaldi.dicoding_event_app.data.local.datastore.SettingPreferences
import com.imaldi.dicoding_event_app.data.local.datastore.dataStore
import com.imaldi.dicoding_event_app.data.local.room.EventDatabase
import com.imaldi.dicoding_event_app.data.remote.retrofit.ApiConfig
import com.imaldi.dicoding_event_app.data.repository.EventRepository

object Injection {
    fun provideRepository(context: Context): EventRepository {
        val apiService = ApiConfig.getApiService()
        val database = EventDatabase.getInstance(context)
        return EventRepository.getInstance(apiService, database.favoriteEventDao())
    }

    fun provideSettingPreferences(context: Context): SettingPreferences {
        return SettingPreferences.getInstance(context.applicationContext.dataStore)
    }
}
