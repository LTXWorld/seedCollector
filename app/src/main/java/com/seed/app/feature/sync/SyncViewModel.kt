package com.seed.app.feature.sync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seed.core.contract.SyncRepository
import com.seed.core.model.SyncItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SyncUiState(
    val loading: Boolean = false,
    val queue: List<SyncItem> = emptyList(),
    val message: String? = null,
)

class SyncViewModel(
    private val syncRepository: SyncRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SyncUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            syncRepository.observeQueue().collect { list ->
                _uiState.update { it.copy(queue = list) }
            }
        }
    }

    fun syncAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, message = null) }
            val summary = syncRepository.syncAll()
            _uiState.update {
                it.copy(
                    loading = false,
                    message = "同步完成：成功 ${summary.success}，失败 ${summary.failed}",
                )
            }
        }
    }
}
