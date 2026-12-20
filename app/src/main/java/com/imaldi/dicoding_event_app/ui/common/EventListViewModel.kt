package com.imaldi.dicoding_event_app.ui.common

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imaldi.dicoding_event_app.data.Result
import com.imaldi.dicoding_event_app.data.remote.response.EventItem
import com.imaldi.dicoding_event_app.data.repository.EventRepository
import kotlinx.coroutines.launch

open class EventListViewModel(
    private val repository: EventRepository,
    private val activeStatus: Int
) : ViewModel() {

    private val _events = MutableLiveData<Result<List<EventItem>>>()
    val events: LiveData<Result<List<EventItem>>> = _events

    init {
        loadEvents()
    }

    fun loadEvents(forceRefresh: Boolean = false) {
        if (!forceRefresh && _events.value is Result.Success) return
        _events.value = Result.Loading
        viewModelScope.launch {
            _events.value = repository.getEvents(active = activeStatus)
        }
    }
}

class UpcomingViewModel(repository: EventRepository) :
    EventListViewModel(repository, activeStatus = 1)

class FinishedViewModel(repository: EventRepository) :
    EventListViewModel(repository, activeStatus = 0)
