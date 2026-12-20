package com.imaldi.dicoding_event_app.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imaldi.dicoding_event_app.data.Result
import com.imaldi.dicoding_event_app.data.remote.response.EventItem
import com.imaldi.dicoding_event_app.data.repository.EventRepository
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: EventRepository
) : ViewModel() {

    private val _upcomingEvents = MutableLiveData<Result<List<EventItem>>>()
    val upcomingEvents: LiveData<Result<List<EventItem>>> = _upcomingEvents

    private val _finishedEvents = MutableLiveData<Result<List<EventItem>>>()
    val finishedEvents: LiveData<Result<List<EventItem>>> = _finishedEvents

    init {
        loadUpcomingEvents()
        loadFinishedEvents()
    }

    fun loadUpcomingEvents(forceRefresh: Boolean = false) {
        if (!forceRefresh && _upcomingEvents.value is Result.Success) return
        _upcomingEvents.value = Result.Loading
        viewModelScope.launch {
            _upcomingEvents.value = when (val result = repository.getEvents(active = 1, limit = MAX_HOME_ITEMS)) {
                is Result.Success -> Result.Success(result.data.take(MAX_HOME_ITEMS))
                is Result.Error -> result
                is Result.Loading -> result
            }
        }
    }

    fun loadFinishedEvents(forceRefresh: Boolean = false) {
        if (!forceRefresh && _finishedEvents.value is Result.Success) return
        _finishedEvents.value = Result.Loading
        viewModelScope.launch {
            _finishedEvents.value = when (val result = repository.getEvents(active = 0, limit = MAX_HOME_ITEMS)) {
                is Result.Success -> Result.Success(result.data.take(MAX_HOME_ITEMS))
                is Result.Error -> result
                is Result.Loading -> result
            }
        }
    }

    companion object {
        private const val MAX_HOME_ITEMS = 5
    }
}
