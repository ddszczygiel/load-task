package com.dszczygiel.loadstask.infrastructure.h2

import com.dszczygiel.loadstask.infrastructure.h2.entity.CustomerDailyTransactionSummaryEntity
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.time.LocalDate

interface CustomerDailyTransactionSummarySpringRepository :
    CoroutineCrudRepository<CustomerDailyTransactionSummaryEntity, Long> {

    suspend fun findByCustomerIdAndSummaryDate(
        customerId: String,
        summaryDate: LocalDate,
    ): CustomerDailyTransactionSummaryEntity?
}
