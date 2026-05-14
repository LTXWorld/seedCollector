package com.seed.core.model

data class WeatherSnapshot(
    val weatherText: String,
    val temperatureC: Double?,
    val humidityPercent: Int?,
    val windLevel: String?,
    val capturedAt: Long,
)

data class AiCandidate(
    val label: String,
    val confidence: Double,
    val modelVersion: String,
)
