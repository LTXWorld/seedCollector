package com.seed.core.model

enum class TaskStatus {
    NOT_STARTED,
    IN_PROGRESS,
    COMPLETED,
    ARCHIVED,
}

data class TaskSummary(
    val id: String,
    val code: String,
    val name: String,
    val status: TaskStatus,
    val areaName: String,
    val targetSpecies: List<String>,
    val updatedAt: Long,
)
