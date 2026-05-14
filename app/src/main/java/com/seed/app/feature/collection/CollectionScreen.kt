package com.seed.app.feature.collection

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.seed.core.contract.CollectionRepository
import com.seed.core.contract.QrCodeRepository
import com.seed.core.contract.QrScannerGateway
import com.seed.core.contract.SyncRepository
import com.seed.core.model.CollectionPointDraft

@Composable
fun CollectionScreen(
    taskId: String,
    collectionRepository: CollectionRepository,
    syncRepository: SyncRepository,
    qrScannerGateway: QrScannerGateway,
    qrCodeRepository: QrCodeRepository,
    onBack: () -> Unit,
) {
    val viewModel: CollectionViewModel = viewModel(
        key = "collection-$taskId",
        factory = simpleViewModelFactory {
            CollectionViewModel(
                taskId = taskId,
                collectionRepository = collectionRepository,
                syncRepository = syncRepository,
                qrScannerGateway = qrScannerGateway,
                qrCodeRepository = qrCodeRepository,
            )
        },
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenSurface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ScreenHeader(
                title = "采集录入",
                subtitle = "任务 $taskId 的采集点、样品与袋签信息",
            ) {
                QuietButton(text = "返回", onClick = onBack)
            }

            uiState.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            uiState.message?.let {
                StatusPill(text = it)
            }

            SectionCard(
                title = "新建采集点",
                subtitle = "先建立点位，再为当前点位追加样品。",
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = uiState.locationName,
                        onValueChange = viewModel::updateLocationName,
                        label = { Text("采集点名称") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = uiState.longitude,
                        onValueChange = viewModel::updateLongitude,
                        label = { Text("经度") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = uiState.latitude,
                        onValueChange = viewModel::updateLatitude,
                        label = { Text("纬度") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = uiState.altitude,
                        onValueChange = viewModel::updateAltitude,
                        label = { Text("海拔(可选)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = uiState.locationDescription,
                        onValueChange = viewModel::updateLocationDescription,
                        label = { Text("地点描述") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(onClick = viewModel::createPoint, enabled = !uiState.loading) {
                        Text("保存采集点")
                    }
                }
            }

            SectionCard(
                title = "新增样品",
                subtitle = "样品会保存到当前选中的采集点。",
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = uiState.speciesName,
                        onValueChange = viewModel::updateSpeciesName,
                        label = { Text("物种名称") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = uiState.category,
                        onValueChange = viewModel::updateCategory,
                        label = { Text("资源类别") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = uiState.quantity,
                        onValueChange = viewModel::updateQuantity,
                        label = { Text("数量") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = uiState.maturity,
                        onValueChange = viewModel::updateMaturity,
                        label = { Text("成熟度") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = uiState.bagCode,
                        onValueChange = viewModel::updateBagCode,
                        label = { Text("袋签编号") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = uiState.note,
                        onValueChange = viewModel::updateNote,
                        label = { Text("备注") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuietButton(
                            text = "扫码验签",
                            onClick = viewModel::fillBagCodeByScan,
                            enabled = !uiState.loading,
                        )
                        Button(onClick = viewModel::addSample, enabled = !uiState.loading) {
                            Text("保存样品")
                        }
                    }
                }
            }

            Text(
                text = "采集点草稿",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            if (uiState.points.isEmpty()) {
                Text(
                    text = "暂无采集点，请先创建。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.points.forEach { point ->
                        PointItem(
                            point = point,
                            active = point.id == uiState.activePointId,
                            onClick = { viewModel.selectPoint(point.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PointItem(
    point: CollectionPointDraft,
    active: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (active) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            1.dp,
            if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
        ),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = point.locationName, style = MaterialTheme.typography.titleMedium)
                if (active) {
                    StatusPill(text = "当前")
                }
            }
            Text(
                text = "编号: ${point.id.takeLast(4)} · 坐标: ${point.longitude}, ${point.latitude}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "样品数: ${point.sampleCount}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
