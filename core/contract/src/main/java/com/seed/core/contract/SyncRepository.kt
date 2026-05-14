package com.seed.core.contract

import com.seed.core.model.SyncItem
import com.seed.core.model.SyncSummary
import kotlinx.coroutines.flow.Flow

interface SyncRepository {
    fun observeQueue(): Flow<List<SyncItem>>

    suspend fun enqueue(item: SyncItem)

    suspend fun syncAll(): SyncSummary
}
