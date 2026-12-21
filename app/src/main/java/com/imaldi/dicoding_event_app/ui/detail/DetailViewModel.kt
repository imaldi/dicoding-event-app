package com.imaldi.dicoding_event_app.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.imaldi.dicoding_event_app.data.Result
import com.imaldi.dicoding_event_app.data.remote.response.EventItem
import com.imaldi.dicoding_event_app.data.repository.EventRepository
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repository: EventRepository
) : ViewModel() {

    private val _eventDetail = MutableLiveData<Result<EventItem>>()
    val eventDetail: LiveData<Result<EventItem>> = _eventDetail

    private var loadedEventId: Int? = null

    fun loadEventDetail(eventId: Int, forceRefresh: Boolean = false) {
        if (!forceRefresh && loadedEventId == eventId && _eventDetail.value is Result.Success) {
            return
        }
        loadedEventId = eventId
        _eventDetail.value = Result.Loading
        viewModelScope.launch {
            _eventDetail.value = repository.getEventDetail(eventId)
        }
    }

    fun isFavorite(eventId: Int): LiveData<Boolean> =
        repository.isFavoriteEvent(eventId).asLiveData()

    fun toggleFavorite(event: EventItem, isCurrentlyFavorite: Boolean) {
        viewModelScope.launch {
            if (isCurrentlyFavorite) {
                repository.removeFavorite(event.id)
            } else {
                repository.addFavorite(event)
            }
        }
    }
}
