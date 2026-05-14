package com.seed.core.model

enum class SyncState {
    LOCAL_SAVED,
    PENDING,
    SYNCING,
    FAILED,
    SYNCED,
}

enum class BizType {
    COLLECTION_POINT,
    SAMPLE,
    TRACK,
    MEDIA,
}

data class SyncItem(
    val id: String,
    val bizType: BizType,
    val bizId: String,
    val state: SyncState,
    val retryCount: Int,
    val lastError: String?,
    val updatedAt: Long,
)

data class SyncSummary(
    val total: Int,
    val success: Int,
    val failed: Int,
)
