package com.seed.core.contract

import com.seed.core.model.AiCandidate
import com.seed.core.model.WeatherSnapshot

interface QrScannerGateway {
    suspend fun scanCode(): Result<String>
}

interface MediaGateway {
    suspend fun capturePhoto(): Result<String>
}

interface WeatherGateway {
    suspend fun queryWeather(
        latitude: Double,
        longitude: Double,
        timestamp: Long,
    ): Result<WeatherSnapshot>
}

interface AiIdentifyGateway {
    suspend fun identify(localImagePath: String): Result<List<AiCandidate>>
}
