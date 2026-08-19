package com.dszczygiel.loadstask.api

import com.dszczygiel.loadstask.domain.model.LoadFundsResultDto
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonPropertyOrder

@JsonPropertyOrder("id", "customer_id", "accepted")
data class LoadResponseJson(
    @JsonProperty("id")
    val id: String,

    @JsonProperty("customer_id")
    val customerId: String,

    @JsonProperty("accepted")
    val accepted: Boolean,
) {

    companion object {
        fun from(result: LoadFundsResultDto): LoadResponseJson =
            LoadResponseJson(
                id = result.id,
                customerId = result.customerId,
                accepted = result.accepted,
            )
    }
}
