package com.dszczygiel.loadstask.domain.model

import com.dszczygiel.loadstask.domain.aux.TimeProvider
import com.dszczygiel.loadstask.domain.model.TransactionSummary.Companion.EmptySummary
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class CustomerDailyTransactionSummary(
    val id: Long = NewId,
    val customerId: String,
    val date: LocalDate = TimeProvider.date(),
    val transactionSummary: TransactionSummary = EmptySummary,
    val createdAt: LocalDateTime = TimeProvider.dateTime(),
    val updatedAt: LocalDateTime = TimeProvider.dateTime(),
    val version: Long = 0L,
) {

    fun withLoad(amount: BigDecimal): CustomerDailyTransactionSummary =
        copy(
            transactionSummary = transactionSummary.withLoad(amount),
            updatedAt = TimeProvider.dateTime(),
            version = version + 1,
        )

    companion object {
        const val NewId = 0L

        fun empty(customerId: String, date: LocalDate): CustomerDailyTransactionSummary =
            CustomerDailyTransactionSummary(customerId = customerId, date = date)
    }
}
