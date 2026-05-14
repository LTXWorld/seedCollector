package com.seed.core.contract

import com.seed.core.model.TaskSummary
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeTasks(): Flow<List<TaskSummary>>

    suspend fun refreshTasks()
}
