package com.timer.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timer.app.data.local.TimerEntity
import com.timer.app.data.local.TimerHistoryEntity
import com.timer.app.data.repository.TimerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailUiState(
    val timer: TimerEntity? = null,
    val history: List<TimerHistoryEntity> = emptyList(),
    val countdown: Triple<Long, Long, Long> = Triple(0, 0, 0),
    val deleted: Boolean = false
)

class TimerDetailViewModel(
    private val repository: TimerRepository,
    private val timerId: Long
) : ViewModel() {

    private val _countdown = MutableStateFlow(Triple(0L, 0L, 0L))

    val uiState: StateFlow<DetailUiState> = combine(
        repository.getAllTimers(),
        repository.getHistoryForTimer(timerId),
        _countdown
    ) { timers, history, countdown ->
        DetailUiState(
            timer = timers.firstOrNull { it.id == timerId },
            history = history,
            countdown = countdown
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailUiState())

    fun toggleEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setEnabled(timerId, enabled)
        }
    }

    fun delete() {
        viewModelScope.launch {
            repository.deleteTimer(timerId)
        }
    }

    fun updateCountdown(nextTriggerMillis: Long) {
        val diff = nextTriggerMillis - System.currentTimeMillis()
        if (diff <= 0) {
            _countdown.value = Triple(0, 0, 0)
            return
        }
        val hours = diff / 3600000
        val minutes = (diff % 3600000) / 60000
        val seconds = (diff % 60000) / 1000
        _countdown.value = Triple(hours, minutes, seconds)
    }
}
