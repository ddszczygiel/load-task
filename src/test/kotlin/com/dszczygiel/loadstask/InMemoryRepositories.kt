package com.dszczygiel.loadstask

import com.dszczygiel.loadstask.domain.CustomerAccountRepository
import com.dszczygiel.loadstask.domain.CustomerDailyTransactionSummaryRepository
import com.dszczygiel.loadstask.domain.CustomerWeeklyTransactionSummaryRepository
import com.dszczygiel.loadstask.domain.LoadLimisProvider
import com.dszczygiel.loadstask.domain.LoadProcessingRepository
import com.dszczygiel.loadstask.domain.model.CustomerAccount
import com.dszczygiel.loadstask.domain.model.CustomerDailyTransactionSummary
import com.dszczygiel.loadstask.domain.model.CustomerWeeklyTransactionSummary
import com.dszczygiel.loadstask.domain.model.LoadLimits
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.atomic.AtomicLong

class InMemoryDailyRepository : CustomerDailyTransactionSummaryRepository {

    private val ids = AtomicLong(1)
    private val store = mutableMapOf<Pair<String, LocalDate>, CustomerDailyTransactionSummary>()

    override suspend fun getCustomerDailyLimit(customerId: String, date: LocalDate) =
        store[customerId to date]

    override suspend fun updateCustomerDailyLimit(
        customerDailyTransactionSummary: CustomerDailyTransactionSummary,
    ) {
        val persisted = customerDailyTransactionSummary.takeUnless { it.id == CustomerDailyTransactionSummary.NewId }
            ?: customerDailyTransactionSummary.copy(id = ids.getAndIncrement())
        store[persisted.customerId to persisted.date] = persisted
    }

    fun current(customerId: String, date: LocalDate) = store[customerId to date]
}

class InMemoryWeeklyRepository : CustomerWeeklyTransactionSummaryRepository {

    private val ids = AtomicLong(1)
    private val store = mutableMapOf<Pair<String, LocalDateTime>, CustomerWeeklyTransactionSummary>()

    override suspend fun getCustomerWeeklyLimit(customerId: String, date: LocalDate) =
        store[customerId to CustomerWeeklyTransactionSummary.weekStartOf(date)]

    override suspend fun updateCustomerWeeklyLimit(
        customerWeeklyTransactionSummary: CustomerWeeklyTransactionSummary,
    ) {
        val persisted = customerWeeklyTransactionSummary.takeUnless { it.id == CustomerWeeklyTransactionSummary.NewId }
            ?: customerWeeklyTransactionSummary.copy(id = ids.getAndIncrement())
        store[persisted.customerId to persisted.startDate] = persisted
    }

    fun current(customerId: String, date: LocalDate) =
        store[customerId to CustomerWeeklyTransactionSummary.weekStartOf(date)]
}

class InMemoryLoadProcessingRepository : LoadProcessingRepository {

    private val seen = mutableSetOf<Pair<String, String>>()

    override suspend fun loadProcessed(loadId: String, customerId: String) =
        (customerId to loadId) in seen

    override suspend fun recordProcessedLoad(loadId: String, customerId: String) {
        seen.add(customerId to loadId)
    }
}

class InMemoryAccountRepository : CustomerAccountRepository {

    private val ids = AtomicLong(1)
    private val store = mutableMapOf<String, CustomerAccount>()

    override suspend fun getCustomerAccount(customerId: String) = store[customerId]

    override suspend fun updateCustomerAccount(customerAccount: CustomerAccount) {
        val persisted = customerAccount.takeUnless { it.id == CustomerAccount.NewId }
            ?: customerAccount.copy(id = ids.getAndIncrement())
        store[persisted.customerId] = persisted
    }

    fun current(customerId: String) = store[customerId]
}

class FixedLoadLimitsProvider(private val limits: LoadLimits = LoadLimits()) : LoadLimisProvider {
    override suspend fun getLoadLimits(): LoadLimits = limits
}
