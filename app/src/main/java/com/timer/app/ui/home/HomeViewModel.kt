package com.timer.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timer.app.data.local.TimerEntity
import com.timer.app.data.repository.TimerRepository
import com.timer.app.model.RepeatType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val timers: List<TimerEntity> = emptyList(),
    val selectedFilter: RepeatType? = null,
    val searchQuery: String = ""
)

class HomeViewModel(private val repository: TimerRepository) : ViewModel() {

    private val _selectedFilter = MutableStateFlow<RepeatType?>(null)
    private val _searchQuery = MutableStateFlow("")

    val uiState: StateFlow<HomeUiState> = combine(
        repository.getAllTimers(),
        _selectedFilter,
        _searchQuery
    ) { timers, filter, query ->
        val filtered = when (filter) {
            null -> timers
            else -> timers.filter { it.repeatType == filter }
        }
        val searched = if (query.isBlank()) filtered
        else filtered.filter { it.name.contains(query, ignoreCase = true) }
        HomeUiState(
            timers = searched,
            selectedFilter = filter,
            searchQuery = query
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    fun selectFilter(filter: RepeatType?) {
        _selectedFilter.value = filter
    }

    fun search(query: String) {
        _searchQuery.value = query
    }

    fun toggleTimer(id: Long, enabled: Boolean) {
        viewModelScope.launch {
            repository.setEnabled(id, enabled)
        }
    }

    fun deleteTimer(id: Long) {
        viewModelScope.launch {
            repository.deleteTimer(id)
        }
    }
}
