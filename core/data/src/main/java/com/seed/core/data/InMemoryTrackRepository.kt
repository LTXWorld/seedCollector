package com.seed.core.data

import com.seed.core.contract.TrackRepository
import com.seed.core.model.TrackSnapshot
import com.seed.core.model.TrackStatus
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InMemoryTrackRepository : TrackRepository {
    private val mutex = Mutex()
    private val _track = MutableStateFlow(TrackSnapshot())
    override val track: StateFlow<TrackSnapshot> = _track.asStateFlow()

    override suspend fun start(taskId: String) {
        mutex.withLock {
            _track.value = TrackSnapshot(
                trackId = newTrackId(),
                taskId = taskId,
                status = TrackStatus.RECORDING,
                distanceMeter = 0.0,
                durationSec = 0,
                pointCount = 0,
                startedAt = System.currentTimeMillis(),
            )
        }
    }

    override suspend fun pause() {
        mutex.withLock {
            val current = _track.value
            if (current.status == TrackStatus.RECORDING) {
                _track.value = current.copy(
                    status = TrackStatus.PAUSED,
                    distanceMeter = current.distanceMeter + 180.5,
                    durationSec = current.durationSec + 95,
                    pointCount = current.pointCount + 12,
                )
            }
        }
    }

    override suspend fun resume() {
        mutex.withLock {
            val current = _track.value
            if (current.status == TrackStatus.PAUSED) {
                _track.value = current.copy(status = TrackStatus.RECORDING)
            }
        }
    }

    override suspend fun stop() {
        mutex.withLock {
            val current = _track.value
            if (current.status == TrackStatus.RECORDING || current.status == TrackStatus.PAUSED) {
                _track.value = current.copy(
                    status = TrackStatus.FINISHED,
                    distanceMeter = current.distanceMeter + 320.7,
                    durationSec = current.durationSec + 140,
                    pointCount = current.pointCount + 16,
                )
            }
        }
    }

    private fun newTrackId(): String {
        return "track-${UUID.randomUUID().toString().take(8)}"
    }
}
