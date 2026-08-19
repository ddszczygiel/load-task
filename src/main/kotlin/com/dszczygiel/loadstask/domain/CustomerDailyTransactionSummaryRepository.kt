package com.dszczygiel.loadstask.domain

import com.dszczygiel.loadstask.domain.model.CustomerDailyTransactionSummary
import java.time.LocalDate

interface CustomerDailyTransactionSummaryRepository {

    suspend fun getCustomerDailyLimit(customerId: String, date: LocalDate): CustomerDailyTransactionSummary?

    suspend fun updateCustomerDailyLimit(customerDailyTransactionSummary: CustomerDailyTransactionSummary)
}