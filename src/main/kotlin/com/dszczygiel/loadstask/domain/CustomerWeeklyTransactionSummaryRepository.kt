package com.dszczygiel.loadstask.domain

import com.dszczygiel.loadstask.domain.model.CustomerWeeklyTransactionSummary
import java.time.LocalDate

interface CustomerWeeklyTransactionSummaryRepository {

    suspend fun getCustomerWeeklyLimit(customerId: String, date: LocalDate): CustomerWeeklyTransactionSummary?

    suspend fun updateCustomerWeeklyLimit(customerWeeklyTransactionSummary: CustomerWeeklyTransactionSummary)
}
