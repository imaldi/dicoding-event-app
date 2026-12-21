package com.imaldi.dicoding_event_app.ui.favorite

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.imaldi.dicoding_event_app.data.local.entity.toEventItem
import com.imaldi.dicoding_event_app.data.remote.response.EventItem
import com.imaldi.dicoding_event_app.data.repository.EventRepository
import kotlinx.coroutines.flow.map

class FavoriteViewModel(
    repository: EventRepository
) : ViewModel() {

    val favoriteEvents: LiveData<List<EventItem>> =
        repository.getFavoriteEvents()
            .map { entities -> entities.map { it.toEventItem() } }
            .asLiveData()
}
