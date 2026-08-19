package com.dszczygiel.loadstask.domain

import arrow.core.Either
import arrow.core.raise.catch
import arrow.core.raise.either
import arrow.core.raise.ensure
import com.dszczygiel.loadstask.domain.aux.DomainError
import com.dszczygiel.loadstask.domain.model.CustomerAccount
import com.dszczygiel.loadstask.domain.model.CustomerDailyTransactionSummary
import com.dszczygiel.loadstask.domain.model.CustomerWeeklyTransactionSummary
import com.dszczygiel.loadstask.domain.model.DailyLoadCountLimitExceeded
import com.dszczygiel.loadstask.domain.model.DailyLoadLimitExceeded
import com.dszczygiel.loadstask.domain.model.LoadFundsDto
import com.dszczygiel.loadstask.domain.model.LoadFundsResultDto
import com.dszczygiel.loadstask.domain.model.LoadLimits
import com.dszczygiel.loadstask.domain.model.LoadStatus
import com.dszczygiel.loadstask.domain.model.PaymentError
import com.dszczygiel.loadstask.domain.model.WeeklyLoadLimitExceeded
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

interface PaymentService {

    @Transactional
    suspend fun loadFunds(dto: LoadFundsDto): Either<DomainError, LoadFundsResultDto>
}

@Service
class PaymentServiceImpl(
    private val loadLimitsProvider: LoadLimisProvider,
    private val dailyTransactionSummaryRepository: CustomerDailyTransactionSummaryRepository,
    private val weeklyTransactionSummaryRepository: CustomerWeeklyTransactionSummaryRepository,
    private val loadProcessingRepository: LoadProcessingRepository,
    private val customerAccountRepository: CustomerAccountRepository,
) : PaymentService {

    private val log = LoggerFactory.getLogger(PaymentServiceImpl::class.java)

    @Transactional
    override suspend fun loadFunds(dto: LoadFundsDto): Either<DomainError, LoadFundsResultDto> = either {
        val (id, customerId, loadAmount, timestamp) = dto

        catch({
            log.info("load funds action, loadId={}, customerId={}, amount={}", id, customerId, loadAmount)

            if (loadProcessingRepository.loadProcessed(id, customerId)) {
                log.info("load already processed, ignoring duplicate, loadId={}, customerId={}", id, customerId)
                return@either LoadFundsResultDto(id, customerId, LoadStatus.ALREADY_PROCESSED)
            }

            // load must be recorded as processed no matter we process it or fail the validation
            // Either.left type is not aborting Spring transaction - this happens only when exception is thrown
            loadProcessingRepository.recordProcessedLoad(id, customerId)

            val loadLimits = loadLimitsProvider.getLoadLimits()
            val loadDate = timestamp.toLocalDate()

            val daily = validateDailyLimits(loadLimits, id, customerId, loadAmount, loadDate).bind()
            val weekly = validateWeeklyLimits(loadLimits, id, customerId, loadAmount, loadDate).bind()

            loadFundsActions(customerId, loadAmount, daily, weekly)
            log.info("load accepted, loadId={}, customerId={}", id, customerId)
            LoadFundsResultDto(id, customerId, LoadStatus.ACCEPTED)
        }) {
            log.info("error while load funds action, loadId={}, customerId={}, amount={}", id, customerId, loadAmount)
            throw it
        }
    }

    private suspend fun loadFundsActions(
        customerId: String,
        loadAmount: BigDecimal,
        daily: CustomerDailyTransactionSummary,
        weekly: CustomerWeeklyTransactionSummary,
    ) {
        dailyTransactionSummaryRepository.updateCustomerDailyLimit(daily.withLoad(loadAmount))
        weeklyTransactionSummaryRepository.updateCustomerWeeklyLimit(weekly.withLoad(loadAmount))

        val account = customerAccountRepository.getCustomerAccount(customerId)
            ?: CustomerAccount(customerId = customerId)
        customerAccountRepository.updateCustomerAccount(account.withLoadAmount(loadAmount))
    }

    private suspend fun validateDailyLimits(
        loadLimits: LoadLimits,
        loadId: String,
        customerId: String,
        loadAmount: BigDecimal,
        loadDate: LocalDate,
    ): Either<PaymentError, CustomerDailyTransactionSummary> = either {
        val dailySummary = dailyTransactionSummaryRepository.getCustomerDailyLimit(customerId, loadDate)
            ?: CustomerDailyTransactionSummary.empty(customerId, loadDate)

        ensure(dailySummary.transactionSummary.numberOfLoads < loadLimits.dailyMaxLoadsCount) {
            log.info("daily load count limit reached, loadId={}, customerId={}", loadId, customerId)
            DailyLoadCountLimitExceeded(maxLoadsPerDay = loadLimits.dailyMaxLoadsCount)
        }

        val updatedDailyAmount = dailySummary.transactionSummary.totalLoadAmount + loadAmount
        ensure(updatedDailyAmount <= loadLimits.dailyMaximumLoadAmount) {
            log.info("daily load amount limit reached, loadId={}, customerId={}", loadId, customerId)
            DailyLoadLimitExceeded(dailyLimit = loadLimits.dailyMaximumLoadAmount)
        }

        dailySummary
    }

    private suspend fun validateWeeklyLimits(
        loadLimits: LoadLimits,
        loadId: String,
        customerId: String,
        loadAmount: BigDecimal,
        loadDate: LocalDate,
    ): Either<PaymentError, CustomerWeeklyTransactionSummary> = either {
        val weeklySummary = weeklyTransactionSummaryRepository.getCustomerWeeklyLimit(customerId, loadDate)
            ?: CustomerWeeklyTransactionSummary.createForWeekOf(customerId, loadDate)

        val updatedWeeklyAmount = weeklySummary.transactionSummary.totalLoadAmount + loadAmount
        ensure(updatedWeeklyAmount <= loadLimits.weeklyMaximumLoadAmount) {
            log.info("weekly load amount limit reached, loadId={}, customerId={}", loadId, customerId)
            WeeklyLoadLimitExceeded(weeklyLimit = loadLimits.weeklyMaximumLoadAmount)
        }

        weeklySummary
    }
}
