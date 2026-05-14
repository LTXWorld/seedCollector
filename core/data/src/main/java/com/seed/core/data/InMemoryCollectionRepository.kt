package com.seed.core.data

import com.seed.core.contract.AddSampleCommand
import com.seed.core.contract.CollectionRepository
import com.seed.core.contract.CreateCollectionPointCommand
import com.seed.core.model.CollectionPointDraft
import com.seed.core.model.RecordStatus
import com.seed.core.model.SampleDraft
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InMemoryCollectionRepository : CollectionRepository {
    private val mutex = Mutex()
    private val pointsState = MutableStateFlow<Map<String, List<CollectionPointDraft>>>(emptyMap())
    private val samplesState = MutableStateFlow<Map<String, List<SampleDraft>>>(emptyMap())

    override fun observeCollectionPoints(taskId: String): Flow<List<CollectionPointDraft>> {
        return pointsState.map { map -> map[taskId].orEmpty() }
    }

    override suspend fun createCollectionPoint(command: CreateCollectionPointCommand): CollectionPointDraft {
        return mutex.withLock {
            val point = CollectionPointDraft(
                id = newId("point"),
                taskId = command.taskId,
                locationName = command.locationName,
                longitude = command.longitude,
                latitude = command.latitude,
                altitude = command.altitude,
                locationDescription = command.locationDescription,
                sampleCount = 0,
                status = RecordStatus.DRAFT,
                createdAt = System.currentTimeMillis(),
            )

            val current = pointsState.value.toMutableMap()
            current[command.taskId] = current[command.taskId].orEmpty() + point
            pointsState.value = current
            point
        }
    }

    override suspend fun addSample(command: AddSampleCommand): SampleDraft {
        return mutex.withLock {
            val sample = SampleDraft(
                id = newId("sample"),
                pointId = command.pointId,
                speciesName = command.speciesName,
                category = command.category,
                quantity = command.quantity,
                maturity = command.maturity,
                bagCode = command.bagCode,
                note = command.note,
                createdAt = System.currentTimeMillis(),
            )

            val samples = samplesState.value.toMutableMap()
            samples[command.pointId] = samples[command.pointId].orEmpty() + sample
            samplesState.value = samples

            val updatedPoints = pointsState.value.mapValues { (_, list) ->
                list.map { point ->
                    if (point.id == command.pointId) {
                        point.copy(sampleCount = point.sampleCount + 1)
                    } else {
                        point
                    }
                }
            }
            pointsState.value = updatedPoints
            sample
        }
    }

    override suspend fun findCollectionPoint(pointId: String): CollectionPointDraft? {
        return mutex.withLock {
            pointsState.value.values.flatten().firstOrNull { it.id == pointId }
        }
    }

    override suspend fun findSample(sampleId: String): SampleDraft? {
        return mutex.withLock {
            samplesState.value.values.flatten().firstOrNull { it.id == sampleId }
        }
    }

    private fun newId(prefix: String): String {
        return "$prefix-${UUID.randomUUID().toString().take(8)}"
    }
}
