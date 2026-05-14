package com.seed.app.feature.task

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.seed.app.common.simpleViewModelFactory
import com.seed.app.ui.components.QuietButton
import com.seed.app.ui.components.ScreenHeader
import com.seed.app.ui.components.ScreenSurface
import com.seed.app.ui.components.SectionCard
import com.seed.app.ui.components.StatusPill
import com.seed.core.contract.TaskRepository
import com.seed.core.model.TaskStatus
import com.seed.core.model.TaskSummary

@Composable
fun TaskListScreen(
    taskRepository: TaskRepository,
    onOpenCollection: (taskId: String) -> Unit,
    onOpenTrack: (taskId: String) -> Unit,
    onOpenSync: () -> Unit,
) {
    val viewModel: TaskViewModel = viewModel(
        factory = simpleViewModelFactory { TaskViewModel(taskRepository) },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenSurface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            ScreenHeader(
                title = "任务列表",
                subtitle = "按任务进入采集录入、轨迹记录或数据同步",
                modifier = Modifier.padding(bottom = 14.dp),
            ) {
                QuietButton(text = "刷新", onClick = viewModel::refresh)
                Button(onClick = onOpenSync) {
                    Text("同步")
                }
            }

            if (uiState.loading) {
                CircularProgressIndicator(modifier = Modifier.padding(top = 24.dp))
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(uiState.tasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        onOpenCollection = { onOpenCollection(task.id) },
                        onOpenTrack = { onOpenTrack(task.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskCard(
    task: TaskSummary,
    onOpenCollection: () -> Unit,
    onOpenTrack: () -> Unit,
) {
    SectionCard(
        title = "${task.code}  ${task.name}",
        subtitle = task.areaName,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(text = task.status.label())
                StatusPill(
                    text = "${task.targetSpecies.size} 种目标物种",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.secondary,
                )
            }
            Text(
                text = "目标物种：${task.targetSpecies.joinToString()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(onClick = onOpenCollection) {
                    Text("采集录入")
                }
                QuietButton(text = "轨迹记录", onClick = onOpenTrack)
            }
        }
    }
}

private fun TaskStatus.label(): String {
    return when (this) {
        TaskStatus.NOT_STARTED -> "未开始"
        TaskStatus.IN_PROGRESS -> "进行中"
        TaskStatus.COMPLETED -> "已完成"
        TaskStatus.ARCHIVED -> "已归档"
    }
}
