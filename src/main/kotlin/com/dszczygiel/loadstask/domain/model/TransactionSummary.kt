package com.dszczygiel.loadstask.domain.model

import com.dszczygiel.loadstask.domain.aux.Extensions
import com.dszczygiel.loadstask.domain.aux.Extensions.asCurrency
import java.math.BigDecimal

data class TransactionSummary(
    val totalLoadAmount: BigDecimal = Extensions.ZeroAmount,
    val numberOfLoads: Int = 0,
) {

    fun withLoad(amount: BigDecimal): TransactionSummary =
        copy(
            totalLoadAmount = (totalLoadAmount + amount).asCurrency(),
            numberOfLoads = numberOfLoads + 1,
        )

    companion object {
        val EmptySummary = TransactionSummary()
    }
}
