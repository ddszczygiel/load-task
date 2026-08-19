package com.dszczygiel.loadstask.domain.model

import java.math.BigDecimal
import java.time.LocalDateTime

data class LoadFundsDto(
    val id: String,
    val customerId: String,
    val loadAmount: BigDecimal,
    val timestamp: LocalDateTime
)
