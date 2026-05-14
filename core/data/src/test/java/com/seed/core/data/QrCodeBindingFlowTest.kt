package com.seed.core.data

import com.seed.core.contract.AddSampleCommand
import com.seed.core.contract.CreateCollectionPointCommand
import com.seed.core.model.BizType
import com.seed.core.model.QrCodeLabel
import com.seed.core.model.QrCodeStatus
import com.seed.core.model.SyncItem
import com.seed.core.model.SyncState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QrCodeBindingFlowTest {
    @Test
    fun sampleSyncBindsUnusedQrCodeToSampleAndPoint() = runBlocking {
        val qrCodeRepository = InMemoryQrCodeRepository(
            initialLabels = listOf(QrCodeLabel(code = "BAG-000001", status = QrCodeStatus.UNUSED))
        )
        val collectionRepository = InMemoryCollectionRepository()
        val syncRepository = InMemorySyncRepository(
            collectionRepository = collectionRepository,
            qrCodeRepository = qrCodeRepository,
        )

        val point = collectionRepository.createCollectionPoint(
            CreateCollectionPointCommand(
                taskId = "task-forest-1",
                locationName = "坡地样点",
                longitude = 118.12,
                latitude = 32.21,
                altitude = null,
                locationDescription = "林缘",
            )
        )
        val sample = collectionRepository.addSample(
            AddSampleCommand(
                pointId = point.id,
                speciesName = "油松",
                category = "种子",
                quantity = 3,
                maturity = "成熟",
                bagCode = "BAG-000001",
                note = "",
            )
        )

        syncRepository.enqueue(sampleSyncItem(sample.id))
        val summary = syncRepository.syncAll()

        val boundLabel = qrCodeRepository.getLabel("BAG-000001").getOrThrow()
        assertEquals(1, summary.success)
        assertEquals(0, summary.failed)
        assertEquals(QrCodeStatus.BOUND, boundLabel.status)
        assertEquals(sample.id, boundLabel.sampleId)
        assertEquals(point.id, boundLabel.pointId)
        assertEquals("task-forest-1", boundLabel.taskId)
    }

    @Test
    fun sampleSyncFailsWhenQrCodeIsAlreadyBound() = runBlocking {
        val qrCodeRepository = InMemoryQrCodeRepository(
            initialLabels = listOf(
                QrCodeLabel(
                    code = "BAG-000002",
                    status = QrCodeStatus.BOUND,
                    sampleId = "sample-existing",
                    pointId = "point-existing",
                    taskId = "task-existing",
                    boundAt = 1_700_000_000_000,
                )
            )
        )
        val collectionRepository = InMemoryCollectionRepository()
        val syncRepository = InMemorySyncRepository(
            collectionRepository = collectionRepository,
            qrCodeRepository = qrCodeRepository,
        )
        val point = collectionRepository.createCollectionPoint(
            CreateCollectionPointCommand(
                taskId = "task-forest-1",
                locationName = "沟谷样点",
                longitude = 118.13,
                latitude = 32.22,
                altitude = null,
                locationDescription = "沟谷",
            )
        )
        val sample = collectionRepository.addSample(
            AddSampleCommand(
                pointId = point.id,
                speciesName = "侧柏",
                category = "种子",
                quantity = 2,
                maturity = "成熟",
                bagCode = "BAG-000002",
                note = "",
            )
        )

        syncRepository.enqueue(sampleSyncItem(sample.id))
        val summary = syncRepository.syncAll()

        val failedItem = syncRepository.observeQueue().first().single()
        assertEquals(0, summary.success)
        assertEquals(1, summary.failed)
        assertEquals(SyncState.FAILED, failedItem.state)
        assertTrue(failedItem.lastError.orEmpty().contains("已绑定"))
    }

    private fun sampleSyncItem(sampleId: String): SyncItem {
        return SyncItem(
            id = "sync-$sampleId",
            bizType = BizType.SAMPLE,
            bizId = sampleId,
            state = SyncState.PENDING,
            retryCount = 0,
            lastError = null,
            updatedAt = 1_700_000_000_000,
        )
    }
}
