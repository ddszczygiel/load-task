package com.dszczygiel.loadstask.domain.model

import com.dszczygiel.loadstask.domain.aux.Extensions.asCurrency
import java.math.BigDecimal

data class LoadLimits(
    val dailyMaxLoadsCount: Int = 3,
    val dailyMaximumLoadAmount: BigDecimal = BigDecimal("5000").asCurrency(),
    val weeklyMaximumLoadAmount: BigDecimal = BigDecimal("20000").asCurrency(),
)
