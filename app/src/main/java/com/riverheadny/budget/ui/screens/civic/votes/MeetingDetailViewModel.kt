package com.riverheadny.budget.ui.screens.civic.votes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.riverheadny.budget.RiverheadApplication
import com.riverheadny.budget.data.LoadState
import com.riverheadny.budget.data.models.MeetingDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MeetingDetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val repository = RiverheadApplication.instance.repository
    private val slug: String = checkNotNull(savedStateHandle["slug"])

    private val _state = MutableStateFlow<LoadState<MeetingDetail>>(LoadState.Loading)
    val state: StateFlow<LoadState<MeetingDetail>> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            // The app's own copy at once, if it has this meeting, then the website's.
            show()
            if (repository.refreshMeetingDetail(slug)) {
                show()
            } else if (_state.value is LoadState.Loading) {
                _state.value = LoadState.Error(
                    "this meeting is newer than the app, and the website did not answer. Check your connection, then open it again.",
                )
            }
        }
    }

    private suspend fun show() {
        runCatching { repository.meetingDetail(slug) }.onSuccess { _state.value = LoadState.Success(it) }
    }
}
