package com.seed.core.data

import com.seed.core.contract.AiIdentifyGateway
import com.seed.core.contract.MediaGateway
import com.seed.core.contract.QrScannerGateway
import com.seed.core.contract.WeatherGateway
import com.seed.core.model.AiCandidate
import com.seed.core.model.WeatherSnapshot
import kotlinx.coroutines.delay

class FakeQrScannerGateway : QrScannerGateway {
    private var nextIndex = 1

    override suspend fun scanCode(): Result<String> {
        delay(120)
        val code = "BAG-${nextIndex.toString().padStart(6, '0')}"
        nextIndex = if (nextIndex >= 10) 1 else nextIndex + 1
        return Result.success(code)
    }
}

class FakeMediaGateway : MediaGateway {
    override suspend fun capturePhoto(): Result<String> {
        delay(240)
        return Result.success("/mock/media/photo_${System.currentTimeMillis()}.jpg")
    }
}

class FakeWeatherGateway : WeatherGateway {
    override suspend fun queryWeather(
        latitude: Double,
        longitude: Double,
        timestamp: Long,
    ): Result<WeatherSnapshot> {
        delay(180)
        return Result.success(
            WeatherSnapshot(
                weatherText = "多云",
                temperatureC = 16.5,
                humidityPercent = 58,
                windLevel = "3级",
                capturedAt = timestamp,
            )
        )
    }
}

class FakeAiIdentifyGateway : AiIdentifyGateway {
    override suspend fun identify(localImagePath: String): Result<List<AiCandidate>> {
        delay(200)
        return Result.success(
            listOf(
                AiCandidate(label = "油松", confidence = 0.82, modelVersion = "seed-ai-placeholder-v0"),
                AiCandidate(label = "侧柏", confidence = 0.51, modelVersion = "seed-ai-placeholder-v0"),
            )
        )
    }
}
