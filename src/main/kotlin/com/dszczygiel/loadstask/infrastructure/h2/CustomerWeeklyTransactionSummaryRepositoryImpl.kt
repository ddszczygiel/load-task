package com.dszczygiel.loadstask.infrastructure.h2

import com.dszczygiel.loadstask.domain.CustomerWeeklyTransactionSummaryRepository
import com.dszczygiel.loadstask.domain.model.CustomerWeeklyTransactionSummary
import com.dszczygiel.loadstask.domain.model.TransactionSummary
import com.dszczygiel.loadstask.infrastructure.h2.entity.CustomerWeeklyTransactionSummaryEntity
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class CustomerWeeklyTransactionSummaryRepositoryImpl(
    private val weeklySpringRepository: CustomerWeeklyTransactionSummarySpringRepository,
) : CustomerWeeklyTransactionSummaryRepository {

    override suspend fun getCustomerWeeklyLimit(
        customerId: String,
        date: LocalDate,
    ): CustomerWeeklyTransactionSummary? {
        val weekStart = CustomerWeeklyTransactionSummary.weekStartOf(date)
        return weeklySpringRepository.findByCustomerIdAndWeekStart(customerId, weekStart)?.toDomain()
    }

    override suspend fun updateCustomerWeeklyLimit(
        customerWeeklyTransactionSummary: CustomerWeeklyTransactionSummary,
    ) {
        weeklySpringRepository.save(customerWeeklyTransactionSummary.toEntity())
    }

    private fun CustomerWeeklyTransactionSummaryEntity.toDomain(): CustomerWeeklyTransactionSummary =
        CustomerWeeklyTransactionSummary(
            id = id ?: CustomerWeeklyTransactionSummary.NewId,
            customerId = customerId,
            startDate = weekStart,
            endDate = weekEnd,
            transactionSummary = TransactionSummary(
                totalLoadAmount = totalLoadAmount,
                numberOfLoads = numberOfLoads,
            ),
            createdAt = createdAt,
            updatedAt = updatedAt,
            version = version,
        )

    private fun CustomerWeeklyTransactionSummary.toEntity(): CustomerWeeklyTransactionSummaryEntity =
        CustomerWeeklyTransactionSummaryEntity(
            id = id.takeUnless { it == CustomerWeeklyTransactionSummary.NewId },
            customerId = customerId,
            weekStart = startDate,
            weekEnd = endDate,
            totalLoadAmount = transactionSummary.totalLoadAmount,
            numberOfLoads = transactionSummary.numberOfLoads,
            createdAt = createdAt,
            updatedAt = updatedAt,
            version = version,
        )
}
