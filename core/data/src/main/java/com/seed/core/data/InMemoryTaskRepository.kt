package com.seed.core.data

import com.seed.core.contract.TaskRepository
import com.seed.core.model.TaskStatus
import com.seed.core.model.TaskSummary
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryTaskRepository : TaskRepository {
    private val tasks = MutableStateFlow(
        listOf(
            TaskSummary(
                id = "task-001",
                code = "ZG2026-001",
                name = "太行山区春季采集",
                status = TaskStatus.IN_PROGRESS,
                areaName = "河北省邢台市内丘县",
                targetSpecies = listOf("油松", "侧柏", "荆条"),
                updatedAt = System.currentTimeMillis(),
            ),
            TaskSummary(
                id = "task-002",
                code = "ZG2026-002",
                name = "坝上草原复采",
                status = TaskStatus.NOT_STARTED,
                areaName = "河北省承德市围场县",
                targetSpecies = listOf("羊草", "冰草"),
                updatedAt = System.currentTimeMillis(),
            ),
        )
    )

    override fun observeTasks(): Flow<List<TaskSummary>> = tasks.asStateFlow()

    override suspend fun refreshTasks() {
        delay(240)
        tasks.value = tasks.value.map { it.copy(updatedAt = System.currentTimeMillis()) }
    }
}
