package com.seed.core.contract

import com.seed.core.model.TrackSnapshot
import kotlinx.coroutines.flow.StateFlow

interface TrackRepository {
    val track: StateFlow<TrackSnapshot>

    suspend fun start(taskId: String)

    suspend fun pause()

    suspend fun resume()

    suspend fun stop()
}
