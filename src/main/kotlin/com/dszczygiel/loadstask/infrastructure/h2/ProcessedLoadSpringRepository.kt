package com.dszczygiel.loadstask.infrastructure.h2

import com.dszczygiel.loadstask.infrastructure.h2.entity.ProcessedLoadEntity
import org.springframework.data.repository.kotlin.CoroutineCrudRepository

interface ProcessedLoadSpringRepository : CoroutineCrudRepository<ProcessedLoadEntity, Long> {

    suspend fun existsByCustomerIdAndLoadId(customerId: String, loadId: String): Boolean
}
