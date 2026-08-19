package com.dszczygiel.loadstask.domain.model

import com.dszczygiel.loadstask.domain.aux.TimeProvider
import com.dszczygiel.loadstask.domain.model.TransactionSummary.Companion.EmptySummary
import java.math.BigDecimal
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters.nextOrSame
import java.time.temporal.TemporalAdjusters.previousOrSame

data class CustomerWeeklyTransactionSummary(
    val id: Long = NewId,
    val customerId: String,
    val startDate: LocalDateTime,
    val endDate: LocalDateTime,
    val transactionSummary: TransactionSummary = EmptySummary,
    val createdAt: LocalDateTime = TimeProvider.dateTime(),
    val updatedAt: LocalDateTime = TimeProvider.dateTime(),
    val version: Long = 0L,
) {

    fun withLoad(amount: BigDecimal): CustomerWeeklyTransactionSummary =
        copy(
            transactionSummary = transactionSummary.withLoad(amount),
            updatedAt = TimeProvider.dateTime(),
            version = version + 1,
        )

    companion object {
        const val NewId = 0L

        fun weekStartOf(date: LocalDate): LocalDateTime =
            date.with(previousOrSame(DayOfWeek.MONDAY)).atStartOfDay()

        fun weekEndOf(date: LocalDate): LocalDateTime =
            date.with(nextOrSame(DayOfWeek.SUNDAY)).atTime(LocalTime.MAX)

        fun createForWeekOf(customerId: String, date: LocalDate): CustomerWeeklyTransactionSummary =
            CustomerWeeklyTransactionSummary(
                customerId = customerId,
                startDate = weekStartOf(date),
                endDate = weekEndOf(date),
            )
    }
}
