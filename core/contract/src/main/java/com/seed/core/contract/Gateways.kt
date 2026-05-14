package com.seed.core.contract

import com.seed.core.model.AiCandidate
import com.seed.core.model.QrCodeLabel
import com.seed.core.model.WeatherSnapshot

interface QrScannerGateway {
    suspend fun scanCode(): Result<String>
}

data class BindQrCodeCommand(
    val code: String,
    val sampleId: String,
    val pointId: String,
    val taskId: String,
    val boundAt: Long,
)

interface QrCodeRepository {
    suspend fun getLabel(code: String): Result<QrCodeLabel>

    suspend fun bindToSample(command: BindQrCodeCommand): Result<QrCodeLabel>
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
