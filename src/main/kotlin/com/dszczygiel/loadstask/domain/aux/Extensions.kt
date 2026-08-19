package com.dszczygiel.loadstask.domain.aux

import java.math.BigDecimal
import java.math.RoundingMode

object Extensions {

    val ZeroAmount = BigDecimal.ZERO.asCurrency()

    fun BigDecimal.asCurrencyString(): String = this.toPlainString()

    fun BigDecimal.asCurrency(): BigDecimal = this.setScale(2, RoundingMode.UNNECESSARY)
}