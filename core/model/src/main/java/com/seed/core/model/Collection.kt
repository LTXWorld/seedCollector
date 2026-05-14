package com.seed.core.model

enum class RecordStatus {
    DRAFT,
    SUBMITTED,
}

data class CollectionPointDraft(
    val id: String,
    val taskId: String,
    val locationName: String,
    val longitude: Double,
    val latitude: Double,
    val altitude: Double?,
    val locationDescription: String,
    val sampleCount: Int,
    val status: RecordStatus,
    val createdAt: Long,
)

data class SampleDraft(
    val id: String,
    val pointId: String,
    val speciesName: String,
    val category: String,
    val quantity: Int,
    val maturity: String,
    val bagCode: String,
    val note: String,
    val createdAt: Long,
)
