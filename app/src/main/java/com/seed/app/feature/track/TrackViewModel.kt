package com.seed.app.feature.track

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seed.core.contract.SyncRepository
import com.seed.core.contract.TrackRepository
import com.seed.core.model.BizType
import com.seed.core.model.SyncItem
import com.seed.core.model.SyncState
import com.seed.core.model.TrackSnapshot
import com.seed.core.model.TrackStatus
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TrackUiState(
    val taskId: String,
    val snapshot: TrackSnapshot = TrackSnapshot(),
    val loading: Boolean = false,
    val errorMessage: String? = null,
    val message: String? = null,
)

class TrackViewModel(
    private val taskId: String,
    private val trackRepository: TrackRepository,
    private val syncRepository: SyncRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrackUiState(taskId = taskId))
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            trackRepository.track.collect { snapshot ->
                _uiState.update { it.copy(snapshot = snapshot) }
            }
        }
    }

    fun start() {
        viewModelScope.launch {
            trackRepository.start(taskId)
            _uiState.update { it.copy(message = "轨迹开始记录") }
        }
    }

    fun pause() {
        viewModelScope.launch {
            trackRepository.pause()
            _uiState.update { it.copy(message = "轨迹已暂停") }
        }
    }

    fun resume() {
        viewModelScope.launch {
            trackRepository.resume()
            _uiState.update { it.copy(message = "轨迹继续记录") }
        }
    }

    fun stop() {
        viewModelScope.launch {
            trackRepository.stop()
            val snapshot = _uiState.value.snapshot
            if (snapshot.status == TrackStatus.FINISHED) {
                syncRepository.enqueue(
                    SyncItem(
                        id = "sync-${UUID.randomUUID().toString().take(8)}",
                        bizType = BizType.TRACK,
                        bizId = snapshot.trackId ?: "unknown-track",
                        state = SyncState.PENDING,
                        retryCount = 0,
                        lastError = null,
                        updatedAt = System.currentTimeMillis(),
                    )
                )
            }
            _uiState.update { it.copy(message = "轨迹结束并加入同步队列") }
        }
    }
}
