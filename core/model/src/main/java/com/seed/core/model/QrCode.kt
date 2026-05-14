package com.seed.core.model

enum class QrCodeStatus {
    UNUSED,
    BOUND,
    VOIDED,
}

data class QrCodeLabel(
    val code: String,
    val status: QrCodeStatus,
    val sampleId: String? = null,
    val pointId: String? = null,
    val taskId: String? = null,
    val boundAt: Long? = null,
)
