package com.seed.core.model

enum class TrackStatus {
    IDLE,
    RECORDING,
    PAUSED,
    FINISHED,
}

data class TrackSnapshot(
    val trackId: String? = null,
    val taskId: String? = null,
    val status: TrackStatus = TrackStatus.IDLE,
    val distanceMeter: Double = 0.0,
    val durationSec: Long = 0L,
    val pointCount: Int = 0,
    val startedAt: Long? = null,
)
