package com.seed.core.data

import com.seed.core.contract.BindQrCodeCommand
import com.seed.core.contract.CollectionRepository
import com.seed.core.contract.QrCodeRepository
import com.seed.core.contract.SyncRepository
import com.seed.core.model.BizType
import com.seed.core.model.SyncItem
import com.seed.core.model.SyncState
import com.seed.core.model.SyncSummary
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InMemorySyncRepository(
    private val collectionRepository: CollectionRepository? = null,
    private val qrCodeRepository: QrCodeRepository? = null,
) : SyncRepository {
    private val mutex = Mutex()
    private val queue = MutableStateFlow<List<SyncItem>>(emptyList())

    override fun observeQueue(): Flow<List<SyncItem>> = queue.asStateFlow()

    override suspend fun enqueue(item: SyncItem) {
        mutex.withLock {
            queue.value = queue.value + item
        }
    }

    override suspend fun syncAll(): SyncSummary {
        return mutex.withLock {
            val before = queue.value
            if (before.isEmpty()) {
                return@withLock SyncSummary(total = 0, success = 0, failed = 0)
            }

            delay(280)
            var successCount = 0
            var failedCount = 0
            val now = System.currentTimeMillis()

            val after = before.map { item ->
                val canSync = item.state == SyncState.PENDING || item.state == SyncState.FAILED || item.state == SyncState.LOCAL_SAVED
                if (!canSync) {
                    return@map item
                }

                val bindingError = bindQrCodeForSampleIfNeeded(item, now)
                val shouldFail = bindingError != null || (item.bizType != BizType.SAMPLE && item.bizId.endsWith("7") && item.retryCount == 0)
                if (shouldFail) {
                    failedCount += 1
                    item.copy(
                        state = SyncState.FAILED,
                        retryCount = item.retryCount + 1,
                        lastError = bindingError ?: "网络波动，等待重试",
                        updatedAt = now,
                    )
                } else {
                    successCount += 1
                    item.copy(
                        state = SyncState.SYNCED,
                        lastError = null,
                        updatedAt = now,
                    )
                }
            }

            queue.value = after
            SyncSummary(total = after.size, success = successCount, failed = failedCount)
        }
    }

    private suspend fun bindQrCodeForSampleIfNeeded(item: SyncItem, now: Long): String? {
        if (item.bizType != BizType.SAMPLE) return null
        val collectionRepository = collectionRepository ?: return null
        val qrCodeRepository = qrCodeRepository ?: return null
        val sample = collectionRepository.findSample(item.bizId)
            ?: return "样品不存在，无法绑定二维码"
        val point = collectionRepository.findCollectionPoint(sample.pointId)
            ?: return "采集点不存在，无法绑定二维码"

        val result = qrCodeRepository.bindToSample(
            BindQrCodeCommand(
                code = sample.bagCode,
                sampleId = sample.id,
                pointId = sample.pointId,
                taskId = point.taskId,
                boundAt = now,
            )
        )
        return result.exceptionOrNull()?.message
    }
}
