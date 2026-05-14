package com.seed.app.feature.track

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.seed.app.ui.components.StatTile
import com.seed.app.ui.components.StatusPill
import com.seed.core.contract.SyncRepository
import com.seed.core.contract.TrackRepository
import com.seed.core.model.TrackStatus

@Composable
fun TrackScreen(
    taskId: String,
    trackRepository: TrackRepository,
    syncRepository: SyncRepository,
    onBack: () -> Unit,
) {
    val viewModel: TrackViewModel = viewModel(
        key = "track-$taskId",
        factory = simpleViewModelFactory {
            TrackViewModel(
                taskId = taskId,
                trackRepository = trackRepository,
                syncRepository = syncRepository,
            )
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenSurface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ScreenHeader(
                title = "轨迹记录",
                subtitle = "任务 $taskId 的路线、里程和点位状态",
            ) {
                QuietButton(text = "返回", onClick = onBack)
            }

            SectionCard(title = "记录概览", subtitle = "当前为模拟轨迹数据，接口已可替换真实定位源。") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(text = uiState.snapshot.status.label())
                        StatusPill(
                            text = "轨迹 ${uiState.snapshot.trackId ?: "-"}",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatTile(
                            label = "里程",
                            value = "${"%.1f".format(uiState.snapshot.distanceMeter)} m",
                            modifier = Modifier.weight(1f),
                        )
                        StatTile(
                            label = "时长",
                            value = "${uiState.snapshot.durationSec} s",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    StatTile(label = "点位数", value = uiState.snapshot.pointCount.toString())
                }
                uiState.message?.let {
                    StatusPill(text = it, modifier = Modifier.padding(top = 10.dp))
                }
            }

            SectionCard(title = "轨迹控制") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(onClick = viewModel::start, modifier = Modifier.weight(1f)) { Text("开始") }
                    QuietButton(text = "暂停", onClick = viewModel::pause, modifier = Modifier.weight(1f))
                    QuietButton(text = "继续", onClick = viewModel::resume, modifier = Modifier.weight(1f))
                    Button(onClick = viewModel::stop, modifier = Modifier.weight(1f)) { Text("结束") }
                }
            }
        }
    }
}

private fun TrackStatus.label(): String {
    return when (this) {
        TrackStatus.IDLE -> "空闲"
        TrackStatus.RECORDING -> "记录中"
        TrackStatus.PAUSED -> "已暂停"
        TrackStatus.FINISHED -> "已结束"
    }
}
