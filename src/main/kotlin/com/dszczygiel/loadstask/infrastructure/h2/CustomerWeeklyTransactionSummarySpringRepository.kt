package com.dszczygiel.loadstask.infrastructure.h2

import com.dszczygiel.loadstask.infrastructure.h2.entity.CustomerWeeklyTransactionSummaryEntity
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.time.LocalDateTime

interface CustomerWeeklyTransactionSummarySpringRepository :
    CoroutineCrudRepository<CustomerWeeklyTransactionSummaryEntity, Long> {

    suspend fun findByCustomerIdAndWeekStart(
        customerId: String,
        weekStart: LocalDateTime,
    ): CustomerWeeklyTransactionSummaryEntity?
}
