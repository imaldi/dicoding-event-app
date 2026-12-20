package com.imaldi.dicoding_event_app.di

import com.imaldi.dicoding_event_app.data.remote.retrofit.ApiConfig
import com.imaldi.dicoding_event_app.data.repository.EventRepository

object Injection {
    fun provideRepository(): EventRepository {
        val apiService = ApiConfig.getApiService()
        return EventRepository.getInstance(apiService)
    }
}
