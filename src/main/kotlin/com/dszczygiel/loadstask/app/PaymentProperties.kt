package com.dszczygiel.loadstask.app

import com.dszczygiel.loadstask.domain.aux.Extensions.asCurrency
import org.springframework.boot.context.properties.ConfigurationProperties
import java.math.BigDecimal

@ConfigurationProperties(prefix = "payment")
data class PaymentProperties(
    val dailyMaxLoadsCount: Int = 3,
    val dailyMaximumLoadAmount: BigDecimal = BigDecimal("5000").asCurrency(),
    val weeklyMaximumLoadAmount: BigDecimal = BigDecimal("20000").asCurrency(),
)