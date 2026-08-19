package com.dszczygiel.loadstask.domain.model

import com.dszczygiel.loadstask.domain.aux.TimeProvider
import com.dszczygiel.loadstask.domain.aux.Extensions.asCurrency
import java.math.BigDecimal
import java.time.LocalDateTime

data class CustomerAccount(
    val id: Long = NewId,
    val customerId: String,
    val amount: BigDecimal = BigDecimal.ZERO.asCurrency(),
    val createdAt: LocalDateTime = TimeProvider.dateTime(),
    val updatedAt: LocalDateTime = TimeProvider.dateTime(),
    val version: Long = 0L,
) {

    fun withLoadAmount(amount: BigDecimal): CustomerAccount =
        this.copy(
            amount = this.amount.plus(amount).asCurrency(),
            updatedAt = TimeProvider.dateTime(),
            version = version + 1,
        )

    companion object {
        const val NewId = 0L
    }
}
