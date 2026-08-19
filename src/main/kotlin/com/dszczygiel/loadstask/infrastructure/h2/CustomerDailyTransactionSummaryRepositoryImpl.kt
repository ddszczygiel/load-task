package com.dszczygiel.loadstask.infrastructure.h2

import com.dszczygiel.loadstask.domain.CustomerDailyTransactionSummaryRepository
import com.dszczygiel.loadstask.domain.model.CustomerDailyTransactionSummary
import com.dszczygiel.loadstask.domain.model.TransactionSummary
import com.dszczygiel.loadstask.infrastructure.h2.entity.CustomerDailyTransactionSummaryEntity
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class CustomerDailyTransactionSummaryRepositoryImpl(
    private val dailySpringRepository: CustomerDailyTransactionSummarySpringRepository,
) : CustomerDailyTransactionSummaryRepository {

    override suspend fun getCustomerDailyLimit(
        customerId: String,
        date: LocalDate,
    ): CustomerDailyTransactionSummary? =
        dailySpringRepository.findByCustomerIdAndSummaryDate(customerId, date)?.toDomain()

    override suspend fun updateCustomerDailyLimit(
        customerDailyTransactionSummary: CustomerDailyTransactionSummary,
    ) {
        dailySpringRepository.save(customerDailyTransactionSummary.toEntity())
    }

    private fun CustomerDailyTransactionSummaryEntity.toDomain(): CustomerDailyTransactionSummary =
        CustomerDailyTransactionSummary(
            id = id ?: CustomerDailyTransactionSummary.NewId,
            customerId = customerId,
            date = summaryDate,
            transactionSummary = TransactionSummary(
                totalLoadAmount = totalLoadAmount,
                numberOfLoads = numberOfLoads,
            ),
            createdAt = createdAt,
            updatedAt = updatedAt,
            version = version,
        )

    private fun CustomerDailyTransactionSummary.toEntity(): CustomerDailyTransactionSummaryEntity =
        CustomerDailyTransactionSummaryEntity(
            id = id.takeUnless { it == CustomerDailyTransactionSummary.NewId },
            customerId = customerId,
            summaryDate = date,
            totalLoadAmount = transactionSummary.totalLoadAmount,
            numberOfLoads = transactionSummary.numberOfLoads,
            createdAt = createdAt,
            updatedAt = updatedAt,
            version = version,
        )
}
