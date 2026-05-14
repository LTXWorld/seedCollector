package com.seed.core.contract

import com.seed.core.model.CollectionPointDraft
import com.seed.core.model.SampleDraft
import kotlinx.coroutines.flow.Flow

data class CreateCollectionPointCommand(
    val taskId: String,
    val locationName: String,
    val longitude: Double,
    val latitude: Double,
    val altitude: Double?,
    val locationDescription: String,
)

data class AddSampleCommand(
    val pointId: String,
    val speciesName: String,
    val category: String,
    val quantity: Int,
    val maturity: String,
    val bagCode: String,
    val note: String,
)

interface CollectionRepository {
    fun observeCollectionPoints(taskId: String): Flow<List<CollectionPointDraft>>

    suspend fun createCollectionPoint(command: CreateCollectionPointCommand): CollectionPointDraft

    suspend fun addSample(command: AddSampleCommand): SampleDraft

    suspend fun findCollectionPoint(pointId: String): CollectionPointDraft?

    suspend fun findSample(sampleId: String): SampleDraft?
}
