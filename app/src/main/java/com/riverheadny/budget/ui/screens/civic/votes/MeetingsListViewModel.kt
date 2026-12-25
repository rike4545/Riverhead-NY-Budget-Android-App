package com.riverheadny.budget.ui.screens.civic.votes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.riverheadny.budget.RiverheadApplication
import com.riverheadny.budget.data.LoadState
import com.riverheadny.budget.data.models.MeetingSchedule
import com.riverheadny.budget.data.models.MeetingsIndex
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MeetingsListViewModel : ViewModel() {
    private val repository = RiverheadApplication.instance.repository

    private val _state = MutableStateFlow<LoadState<MeetingsIndex>>(LoadState.Loading)
    val state: StateFlow<LoadState<MeetingsIndex>> = _state.asStateFlow()

    private val _schedule = MutableStateFlow<MeetingSchedule?>(null)
    val schedule: StateFlow<MeetingSchedule?> = _schedule.asStateFlow()

    init {
        viewModelScope.launch { repository.refreshMeetings() }
        // The app's own copies at once, then the website's when they arrive.
        viewModelScope.launch {
            repository.meetingUpdates.collect {
                _schedule.value = runCatching { repository.meetingSchedule() }.getOrNull()
                _state.value = try {
                    LoadState.Success(repository.meetingsIndex())
                } catch (e: Exception) {
                    LoadState.Error(e.message ?: "unknown error")
                }
            }
        }
    }
}
