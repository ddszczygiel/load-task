package com.dszczygiel.loadstask.api

import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

data class LoadRequestJson(
    @JsonProperty("id")
    val id: String,

    @JsonProperty("customer_id")
    val customerId: String,

    @JsonProperty("load_amount")
    val loadAmount: String,

    @JsonProperty("time")
    val time: String,
) {

    val amount: BigDecimal
        get() = BigDecimal(loadAmount.removePrefix("$").replace(",", "").trim())

    val timestamp: LocalDateTime
        get() = Instant.parse(time).atZone(ZoneOffset.UTC).toLocalDateTime()
}
