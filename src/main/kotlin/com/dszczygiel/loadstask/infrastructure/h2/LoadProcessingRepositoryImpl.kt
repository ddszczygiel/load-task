package com.dszczygiel.loadstask.infrastructure.h2

import com.dszczygiel.loadstask.domain.LoadProcessingRepository
import com.dszczygiel.loadstask.infrastructure.h2.entity.ProcessedLoadEntity
import org.springframework.stereotype.Repository

@Repository
class LoadProcessingRepositoryImpl(
    private val processedLoadSpringRepository: ProcessedLoadSpringRepository,
) : LoadProcessingRepository {

    override suspend fun loadProcessed(loadId: String, customerId: String): Boolean =
        processedLoadSpringRepository.existsByCustomerIdAndLoadId(customerId, loadId)

    override suspend fun recordProcessedLoad(loadId: String, customerId: String) {
        processedLoadSpringRepository.save(
            ProcessedLoadEntity(customerId = customerId, loadId = loadId),
        )
    }
}
