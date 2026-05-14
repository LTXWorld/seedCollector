package com.seed.app.feature.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seed.core.contract.AddSampleCommand
import com.seed.core.contract.CollectionRepository
import com.seed.core.contract.CreateCollectionPointCommand
import com.seed.core.contract.QrCodeRepository
import com.seed.core.contract.QrScannerGateway
import com.seed.core.contract.SyncRepository
import com.seed.core.model.BizType
import com.seed.core.model.CollectionPointDraft
import com.seed.core.model.QrCodeStatus
import com.seed.core.model.SyncItem
import com.seed.core.model.SyncState
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CollectionUiState(
    val taskId: String,
    val points: List<CollectionPointDraft> = emptyList(),
    val activePointId: String? = null,
    val locationName: String = "",
    val longitude: String = "",
    val latitude: String = "",
    val altitude: String = "",
    val locationDescription: String = "",
    val speciesName: String = "",
    val category: String = "种子",
    val quantity: String = "1",
    val maturity: String = "成熟",
    val bagCode: String = "",
    val note: String = "",
    val loading: Boolean = false,
    val errorMessage: String? = null,
    val message: String? = null,
)

class CollectionViewModel(
    private val taskId: String,
    private val collectionRepository: CollectionRepository,
    private val syncRepository: SyncRepository,
    private val qrScannerGateway: QrScannerGateway,
    private val qrCodeRepository: QrCodeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CollectionUiState(taskId = taskId))
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            collectionRepository.observeCollectionPoints(taskId).collect { list ->
                _uiState.update { state ->
                    val active = state.activePointId ?: list.lastOrNull()?.id
                    state.copy(points = list, activePointId = active)
                }
            }
        }
    }

    fun selectPoint(pointId: String) {
        _uiState.update { it.copy(activePointId = pointId) }
    }

    fun updateLocationName(value: String) {
        _uiState.update { it.copy(locationName = value, errorMessage = null) }
    }

    fun updateLongitude(value: String) {
        _uiState.update { it.copy(longitude = value, errorMessage = null) }
    }

    fun updateLatitude(value: String) {
        _uiState.update { it.copy(latitude = value, errorMessage = null) }
    }

    fun updateAltitude(value: String) {
        _uiState.update { it.copy(altitude = value, errorMessage = null) }
    }

    fun updateLocationDescription(value: String) {
        _uiState.update { it.copy(locationDescription = value, errorMessage = null) }
    }

    fun updateSpeciesName(value: String) {
        _uiState.update { it.copy(speciesName = value, errorMessage = null) }
    }

    fun updateCategory(value: String) {
        _uiState.update { it.copy(category = value, errorMessage = null) }
    }

    fun updateQuantity(value: String) {
        _uiState.update { it.copy(quantity = value, errorMessage = null) }
    }

    fun updateMaturity(value: String) {
        _uiState.update { it.copy(maturity = value, errorMessage = null) }
    }

    fun updateBagCode(value: String) {
        _uiState.update { it.copy(bagCode = value, errorMessage = null) }
    }

    fun updateNote(value: String) {
        _uiState.update { it.copy(note = value, errorMessage = null) }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun createPoint() {
        val state = _uiState.value
        if (state.loading) return

        val longitude = state.longitude.toDoubleOrNull()
        val latitude = state.latitude.toDoubleOrNull()
        if (state.locationName.isBlank() || longitude == null || latitude == null) {
            _uiState.update { it.copy(errorMessage = "请填写采集点名称、经度和纬度") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, errorMessage = null, message = null) }

            val point = collectionRepository.createCollectionPoint(
                CreateCollectionPointCommand(
                    taskId = taskId,
                    locationName = state.locationName,
                    longitude = longitude,
                    latitude = latitude,
                    altitude = state.altitude.toDoubleOrNull(),
                    locationDescription = state.locationDescription,
                )
            )

            syncRepository.enqueue(
                SyncItem(
                    id = newSyncId(),
                    bizType = BizType.COLLECTION_POINT,
                    bizId = point.id,
                    state = SyncState.PENDING,
                    retryCount = 0,
                    lastError = null,
                    updatedAt = System.currentTimeMillis(),
                )
            )

            _uiState.update {
                it.copy(
                    loading = false,
                    activePointId = point.id,
                    message = "采集点已保存到本地草稿",
                )
            }
        }
    }

    fun addSample() {
        val state = _uiState.value
        if (state.loading) return

        val pointId = state.activePointId
        if (pointId.isNullOrBlank()) {
            _uiState.update { it.copy(errorMessage = "请先创建或选择采集点") }
            return
        }

        val quantity = state.quantity.toIntOrNull()
        if (state.speciesName.isBlank() || quantity == null || quantity <= 0 || state.bagCode.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请填写物种、数量和袋签编号") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, errorMessage = null, message = null) }

            val sample = collectionRepository.addSample(
                AddSampleCommand(
                    pointId = pointId,
                    speciesName = state.speciesName,
                    category = state.category,
                    quantity = quantity,
                    maturity = state.maturity,
                    bagCode = state.bagCode,
                    note = state.note,
                )
            )

            syncRepository.enqueue(
                SyncItem(
                    id = newSyncId(),
                    bizType = BizType.SAMPLE,
                    bizId = sample.id,
                    state = SyncState.PENDING,
                    retryCount = 0,
                    lastError = null,
                    updatedAt = System.currentTimeMillis(),
                )
            )

            _uiState.update {
                it.copy(
                    loading = false,
                    message = "样品记录已保存并进入待同步队列",
                )
            }
        }
    }

    fun fillBagCodeByScan() {
        viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = null, message = null) }
            qrScannerGateway.scanCode()
                .onSuccess { code ->
                    qrCodeRepository.getLabel(code)
                        .onSuccess { label ->
                            when (label.status) {
                                QrCodeStatus.UNUSED -> {
                                    _uiState.update {
                                        it.copy(bagCode = code, message = "袋签可用，已读取：$code")
                                    }
                                }
                                QrCodeStatus.BOUND -> {
                                    _uiState.update { it.copy(errorMessage = "该二维码已绑定样品，请更换袋签：$code") }
                                }
                                QrCodeStatus.VOIDED -> {
                                    _uiState.update { it.copy(errorMessage = "该二维码已作废，请更换袋签：$code") }
                                }
                            }
                        }
                        .onFailure { throwable ->
                            _uiState.update {
                                it.copy(errorMessage = throwable.message ?: "二维码不在标签池中，请更换袋签")
                            }
                        }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(errorMessage = throwable.message ?: "扫码失败，请手工输入")
                    }
                }
        }
    }

    private fun newSyncId(): String = "sync-${UUID.randomUUID().toString().take(8)}"
}
