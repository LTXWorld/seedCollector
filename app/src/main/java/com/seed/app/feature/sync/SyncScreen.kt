package com.seed.app.feature.sync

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
import com.seed.core.contract.SyncRepository
import com.seed.core.model.BizType
import com.seed.core.model.SyncItem
import com.seed.core.model.SyncState

@Composable
fun SyncScreen(
    syncRepository: SyncRepository,
    onBack: () -> Unit,
) {
    val viewModel: SyncViewModel = viewModel(
        factory = simpleViewModelFactory { SyncViewModel(syncRepository) },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenSurface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            ScreenHeader(
                title = "同步中心",
                subtitle = "查看本地队列并推送待同步业务数据",
                modifier = Modifier.padding(bottom = 12.dp),
            ) {
                Button(onClick = viewModel::syncAll, enabled = !uiState.loading) {
                    Text("一键同步")
                }
                QuietButton(text = "返回", onClick = onBack)
            }

            uiState.message?.let {
                StatusPill(text = it, modifier = Modifier.padding(bottom = 10.dp))
            }

            if (uiState.queue.isEmpty()) {
                SectionCard(title = "队列为空") {
                    Text(
                        text = "当前没有待同步数据",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(uiState.queue, key = { it.id }) { item ->
                        SyncItemCard(item = item)
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncItemCard(item: SyncItem) {
    SectionCard(
        title = item.bizType.label(),
        subtitle = "业务ID: ${item.bizId}",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(text = item.state.label())
                StatusPill(
                    text = "重试 ${item.retryCount}",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.secondary,
                )
            }
            if (!item.lastError.isNullOrBlank()) {
                Text(
                    text = "错误: ${item.lastError}",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

private fun SyncState.label(): String {
    return when (this) {
        SyncState.LOCAL_SAVED -> "本地已保存"
        SyncState.PENDING -> "待同步"
        SyncState.SYNCING -> "同步中"
        SyncState.FAILED -> "同步失败"
        SyncState.SYNCED -> "已同步"
    }
}

private fun BizType.label(): String {
    return when (this) {
        BizType.COLLECTION_POINT -> "采集点"
        BizType.SAMPLE -> "样品"
        BizType.TRACK -> "轨迹"
        BizType.MEDIA -> "媒体"
    }
}
