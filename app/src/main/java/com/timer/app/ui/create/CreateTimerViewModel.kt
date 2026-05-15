package com.timer.app.ui.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timer.app.data.local.TimerEntity
import com.timer.app.data.repository.TimerRepository
import com.timer.app.model.IconStyle
import com.timer.app.model.RepeatType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateTimerUiState(
    val id: Long = 0,
    val name: String = "",
    val repeatType: RepeatType = RepeatType.WEEKLY,
    val weekDays: Set<Int> = emptySet(),
    val monthDays: Set<Int> = emptySet(),
    val hour: Int = 10,
    val minute: Int = 0,
    val ringtoneName: String = "默认铃声",
    val ringtoneUri: String = "",
    val note: String = "",
    val isEditing: Boolean = false,
    val savedId: Long? = null
)

class CreateTimerViewModel(private val repository: TimerRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateTimerUiState())
    val uiState: StateFlow<CreateTimerUiState> = _uiState.asStateFlow()

    fun loadTimer(timerId: Long) {
        viewModelScope.launch {
            val timer = repository.getTimerById(timerId) ?: return@launch
            _uiState.update {
                it.copy(
                    id = timer.id,
                    name = timer.name,
                    repeatType = timer.repeatType,
                    weekDays = timer.weekDays.split(",").mapNotNull { s -> s.trim().toIntOrNull() }.toSet(),
                    monthDays = timer.monthDays.split(",").mapNotNull { s -> s.trim().toIntOrNull() }.toSet(),
                    hour = timer.hour,
                    minute = timer.minute,
                    ringtoneName = timer.ringtoneName,
                    ringtoneUri = timer.ringtoneUri,
                    note = timer.note,
                    isEditing = true
                )
            }
        }
    }

    fun setName(name: String) = _uiState.update { it.copy(name = name) }
    fun setRepeatType(type: RepeatType) = _uiState.update { it.copy(repeatType = type) }
    fun toggleWeekDay(day: Int) = _uiState.update { it.copy(weekDays = if (day in it.weekDays) it.weekDays - day else it.weekDays + day) }
    fun toggleMonthDay(day: Int) = _uiState.update { it.copy(monthDays = if (day in it.monthDays) it.monthDays - day else it.monthDays + day) }
    fun setHour(hour: Int) = _uiState.update { it.copy(hour = hour) }
    fun setMinute(minute: Int) = _uiState.update { it.copy(minute = minute) }
    fun setNote(note: String) = _uiState.update { it.copy(note = note) }
    fun setRingtone(name: String, uri: String) = _uiState.update { it.copy(ringtoneName = name, ringtoneUri = uri) }

    fun save() {
        val state = _uiState.value
        if (state.name.isBlank()) return

        viewModelScope.launch {
            val entity = TimerEntity(
                id = if (state.isEditing) state.id else 0,
                name = state.name,
                repeatType = state.repeatType,
                weekDays = state.weekDays.sorted().joinToString(","),
                monthDays = state.monthDays.sorted().joinToString(","),
                hour = state.hour,
                minute = state.minute,
                ringtoneName = state.ringtoneName,
                ringtoneUri = state.ringtoneUri,
                note = state.note,
                iconStyle = IconStyle.entries.random()
            )

            val savedId = if (state.isEditing) {
                repository.updateTimer(entity)
                state.id
            } else {
                repository.insertTimer(entity)
            }
            _uiState.update { it.copy(savedId = savedId) }
        }
    }
}
