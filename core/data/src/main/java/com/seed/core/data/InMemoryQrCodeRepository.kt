package com.seed.core.data

import com.seed.core.contract.BindQrCodeCommand
import com.seed.core.contract.QrCodeRepository
import com.seed.core.model.QrCodeLabel
import com.seed.core.model.QrCodeStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InMemoryQrCodeRepository(
    initialLabels: List<QrCodeLabel> = defaultLabels(),
) : QrCodeRepository {
    private val mutex = Mutex()
    private val labels = MutableStateFlow(initialLabels.associateBy { it.code })

    override suspend fun getLabel(code: String): Result<QrCodeLabel> {
        return mutex.withLock {
            labels.value[code]?.let { Result.success(it) }
                ?: Result.failure(IllegalArgumentException("二维码不存在：$code"))
        }
    }

    override suspend fun bindToSample(command: BindQrCodeCommand): Result<QrCodeLabel> {
        return mutex.withLock {
            val current = labels.value[command.code]
                ?: return@withLock Result.failure(IllegalArgumentException("二维码不存在：${command.code}"))

            when (current.status) {
                QrCodeStatus.UNUSED -> {
                    val bound = current.copy(
                        status = QrCodeStatus.BOUND,
                        sampleId = command.sampleId,
                        pointId = command.pointId,
                        taskId = command.taskId,
                        boundAt = command.boundAt,
                    )
                    labels.value = labels.value + (command.code to bound)
                    Result.success(bound)
                }
                QrCodeStatus.BOUND -> Result.failure(IllegalStateException("二维码已绑定：${command.code}"))
                QrCodeStatus.VOIDED -> Result.failure(IllegalStateException("二维码已作废：${command.code}"))
            }
        }
    }

    companion object {
        private fun defaultLabels(): List<QrCodeLabel> {
            return (1..10).map { index ->
                QrCodeLabel(
                    code = "BAG-${index.toString().padStart(6, '0')}",
                    status = QrCodeStatus.UNUSED,
                )
            } + QrCodeLabel(code = "BAG-VOID-001", status = QrCodeStatus.VOIDED)
        }
    }
}
