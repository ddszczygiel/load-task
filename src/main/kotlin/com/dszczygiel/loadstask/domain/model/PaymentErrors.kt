package com.dszczygiel.loadstask.domain.model

import com.dszczygiel.loadstask.domain.aux.DomainError
import com.dszczygiel.loadstask.domain.aux.Extensions.asCurrencyString
import java.math.BigDecimal

sealed class PaymentError(code: String) : DomainError(code)

data class DailyLoadCountLimitExceeded(val maxLoadsPerDay: Int) : PaymentError("daily_load_count_limit_exceeded") {
    override val metadata: Map<String, String>
        get() = mapOf("daily_max_loads" to maxLoadsPerDay.toString())
}

data class DailyLoadLimitExceeded(val dailyLimit: BigDecimal) : PaymentError("daily_load_limit_exceeded") {
    override val metadata: Map<String, String>
        get() = mapOf("daily_limit" to dailyLimit.asCurrencyString())
}

data class WeeklyLoadLimitExceeded(val weeklyLimit: BigDecimal) : PaymentError("weekly_load_limit_exceeded") {
    override val metadata: Map<String, String>
        get() = mapOf("weekly_limit" to weeklyLimit.asCurrencyString())
}
