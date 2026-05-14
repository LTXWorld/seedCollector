package com.seed.core.data

import com.seed.core.contract.AiIdentifyGateway
import com.seed.core.contract.AuthRepository
import com.seed.core.contract.CollectionRepository
import com.seed.core.contract.MediaGateway
import com.seed.core.contract.QrCodeRepository
import com.seed.core.contract.QrScannerGateway
import com.seed.core.contract.SyncRepository
import com.seed.core.contract.TaskRepository
import com.seed.core.contract.TrackRepository
import com.seed.core.contract.WeatherGateway

interface AppContainer {
    val authRepository: AuthRepository
    val taskRepository: TaskRepository
    val collectionRepository: CollectionRepository
    val trackRepository: TrackRepository
    val syncRepository: SyncRepository

    val qrScannerGateway: QrScannerGateway
    val qrCodeRepository: QrCodeRepository
    val mediaGateway: MediaGateway
    val weatherGateway: WeatherGateway
    val aiIdentifyGateway: AiIdentifyGateway
}

class DefaultAppContainer : AppContainer {
    override val authRepository: AuthRepository = InMemoryAuthRepository()
    override val taskRepository: TaskRepository = InMemoryTaskRepository()
    override val collectionRepository: CollectionRepository = InMemoryCollectionRepository()
    override val trackRepository: TrackRepository = InMemoryTrackRepository()
    override val qrCodeRepository: QrCodeRepository = InMemoryQrCodeRepository()
    override val syncRepository: SyncRepository = InMemorySyncRepository(
        collectionRepository = collectionRepository,
        qrCodeRepository = qrCodeRepository,
    )

    override val qrScannerGateway: QrScannerGateway = FakeQrScannerGateway()
    override val mediaGateway: MediaGateway = FakeMediaGateway()
    override val weatherGateway: WeatherGateway = FakeWeatherGateway()
    override val aiIdentifyGateway: AiIdentifyGateway = FakeAiIdentifyGateway()
}
