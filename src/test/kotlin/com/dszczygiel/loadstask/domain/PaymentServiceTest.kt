package com.dszczygiel.loadstask.domain

import arrow.core.Either
import com.dszczygiel.loadstask.domain.aux.DomainError
import com.dszczygiel.loadstask.domain.model.DailyLoadCountLimitExceeded
import com.dszczygiel.loadstask.domain.model.DailyLoadLimitExceeded
import com.dszczygiel.loadstask.domain.model.LoadFundsDto
import com.dszczygiel.loadstask.domain.model.LoadFundsResultDto
import com.dszczygiel.loadstask.domain.model.LoadStatus
import com.dszczygiel.loadstask.domain.model.WeeklyLoadLimitExceeded
import com.dszczygiel.loadstask.FixedLoadLimitsProvider
import com.dszczygiel.loadstask.InMemoryAccountRepository
import com.dszczygiel.loadstask.InMemoryDailyRepository
import com.dszczygiel.loadstask.InMemoryLoadProcessingRepository
import com.dszczygiel.loadstask.InMemoryWeeklyRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PaymentServiceTest {

    private val dailyRepository = InMemoryDailyRepository()
    private val weeklyRepository = InMemoryWeeklyRepository()
    private val loadProcessingRepository = InMemoryLoadProcessingRepository()
    private val accountRepository = InMemoryAccountRepository()

    private val service = PaymentServiceImpl(
        loadLimitsProvider = FixedLoadLimitsProvider(),
        dailyTransactionSummaryRepository = dailyRepository,
        weeklyTransactionSummaryRepository = weeklyRepository,
        loadProcessingRepository = loadProcessingRepository,
        customerAccountRepository = accountRepository,
    )

    private val customer = "customer-1"

    private val monday = LocalDateTime.of(2000, 1, 3, 12, 0)
    private val tuesday = monday.plusDays(1)
    private val wednesday = monday.plusDays(2)
    private val thursday = monday.plusDays(3)
    private val friday = monday.plusDays(4)
    private val nextMonday = monday.plusDays(7)

    private var loadCounter = 0

    private fun dto(amount: String, at: LocalDateTime, id: String = "load-${loadCounter++}") =
        LoadFundsDto(id = id, customerId = customer, loadAmount = BigDecimal(amount), timestamp = at)

    @Test
    fun `first load within all limits is accepted and recorded`() = runTest {
        val result = service.loadFunds(dto("1000.00", monday))

        assertAccepted(result)

        val daily = assertNotNull(dailyRepository.current(customer, monday.toLocalDate()))
        assertEquals(1, daily.transactionSummary.numberOfLoads)
        assertAmount("1000.00", daily.transactionSummary.totalLoadAmount)

        val weekly = assertNotNull(weeklyRepository.current(customer, monday.toLocalDate()))
        assertAmount("1000.00", weekly.transactionSummary.totalLoadAmount)

        assertAmount("1000.00", assertNotNull(accountRepository.current(customer)).amount)
    }

    @Test
    fun `duplicate load id for same customer is ignored and not reprocessed`() = runTest {
        val first = service.loadFunds(dto("1000.00", monday, id = "dup"))
        val second = service.loadFunds(dto("1000.00", monday, id = "dup"))

        assertAccepted(first)
        assertAlreadyProcessed(second)
        assertEquals(1, dailyRepository.current(customer, monday.toLocalDate())!!.transactionSummary.numberOfLoads)
        assertAmount("1000.00", accountRepository.current(customer)!!.amount)
    }

    @Test
    fun `fourth load in a day is declined by the daily count limit`() = runTest {
        repeat(3) { assertAccepted(service.loadFunds(dto("100.00", monday))) }

        assertDeclinedWith<DailyLoadCountLimitExceeded>(service.loadFunds(dto("100.00", monday)))

        assertEquals(3, dailyRepository.current(customer, monday.toLocalDate())!!.transactionSummary.numberOfLoads)
    }

    @Test
    fun `load reaching exactly the daily amount limit is accepted`() = runTest {
        assertAccepted(service.loadFunds(dto("5000.00", monday)))

        assertAmount(
            "5000.00",
            dailyRepository.current(customer, monday.toLocalDate())!!.transactionSummary.totalLoadAmount
        )
    }

    @Test
    fun `load one cent over the daily amount limit is declined`() = runTest {
        assertDeclinedWith<DailyLoadLimitExceeded>(service.loadFunds(dto("5000.01", monday)))

        assertNull(dailyRepository.current(customer, monday.toLocalDate()))
    }

    @Test
    fun `load that pushes the daily total over the limit is declined`() = runTest {
        assertAccepted(service.loadFunds(dto("3000.00", monday)))

        assertDeclinedWith<DailyLoadLimitExceeded>(service.loadFunds(dto("3000.00", monday)))

        assertAmount(
            "3000.00",
            dailyRepository.current(customer, monday.toLocalDate())!!.transactionSummary.totalLoadAmount
        )
    }

    @Test
    fun `loads reaching exactly the weekly amount limit are accepted`() = runTest {
        listOf(monday, tuesday, wednesday, thursday).forEach { day ->
            assertAccepted(service.loadFunds(dto("5000.00", day)))
        }

        assertAmount(
            "20000.00",
            weeklyRepository.current(customer, monday.toLocalDate())!!.transactionSummary.totalLoadAmount
        )
    }

    @Test
    fun `load over the weekly amount limit is declined even when the day is fresh`() = runTest {
        listOf(monday, tuesday, wednesday, thursday).forEach { day ->
            service.loadFunds(dto("5000.00", day))
        }

        assertDeclinedWith<WeeklyLoadLimitExceeded>(service.loadFunds(dto("0.01", friday)))

        assertNull(dailyRepository.current(customer, friday.toLocalDate()))
    }

    @Test
    fun `daily limits reset on a new day`() = runTest {
        assertAccepted(service.loadFunds(dto("5000.00", monday)))
        assertDeclinedWith<DailyLoadLimitExceeded>(service.loadFunds(dto("0.01", monday)))

        assertAccepted(service.loadFunds(dto("5000.00", tuesday)))

        assertEquals(1, dailyRepository.current(customer, tuesday.toLocalDate())!!.transactionSummary.numberOfLoads)
    }

    @Test
    fun `weekly limits reset on a new week`() = runTest {
        listOf(monday, tuesday, wednesday, thursday).forEach { day ->
            service.loadFunds(dto("5000.00", day))
        }
        assertDeclinedWith<WeeklyLoadLimitExceeded>(service.loadFunds(dto("0.01", friday)))

        assertAccepted(service.loadFunds(dto("5000.00", nextMonday)))

        assertAmount(
            "5000.00",
            weeklyRepository.current(customer, nextMonday.toLocalDate())!!.transactionSummary.totalLoadAmount
        )
    }

    @Test
    fun `declined load is still recorded so its duplicate is ignored`() = runTest {
        val declined = service.loadFunds(dto("6000.00", monday, id = "over"))
        val duplicate = service.loadFunds(dto("6000.00", monday, id = "over"))

        assertDeclinedWith<DailyLoadLimitExceeded>(declined)
        assertAlreadyProcessed(duplicate)
    }

    @Test
    fun `accepted loads accumulate the account balance`() = runTest {
        service.loadFunds(dto("1000.00", monday))
        service.loadFunds(dto("2000.00", monday))

        assertAmount("3000.00", accountRepository.current(customer)!!.amount)
    }

    private fun assertAccepted(result: Either<DomainError, LoadFundsResultDto>) {
        val dto = assertNotNull(result.getOrNull(), "expected an accepted (Right) result but was $result")
        assertEquals(LoadStatus.ACCEPTED, dto.status)
        assertTrue(dto.accepted)
    }

    private fun assertAlreadyProcessed(result: Either<DomainError, LoadFundsResultDto>) {
        val dto = assertNotNull(result.getOrNull(), "expected an already-processed (Right) result but was $result")
        assertEquals(LoadStatus.ALREADY_PROCESSED, dto.status)
    }

    private inline fun <reified E : DomainError> assertDeclinedWith(result: Either<DomainError, LoadFundsResultDto>) {
        val error = assertNotNull(result.leftOrNull(), "expected a declined (Left) result but was $result")
        assertTrue(error is E, "expected ${E::class.simpleName} but was ${error::class.simpleName}")
    }

    private fun assertAmount(expected: String, actual: BigDecimal) {
        assertTrue(
            BigDecimal(expected).compareTo(actual) == 0,
            "expected amount $expected but was $actual",
        )
    }
}
