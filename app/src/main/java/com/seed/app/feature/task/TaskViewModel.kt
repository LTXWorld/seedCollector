package com.seed.app.feature.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seed.core.contract.TaskRepository
import com.seed.core.model.TaskSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TaskUiState(
    val loading: Boolean = true,
    val tasks: List<TaskSummary> = emptyList(),
)

class TaskViewModel(
    private val taskRepository: TaskRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            taskRepository.observeTasks().collect { list ->
                _uiState.update { it.copy(loading = false, tasks = list) }
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true) }
            taskRepository.refreshTasks()
            _uiState.update { it.copy(loading = false) }
        }
    }
}
