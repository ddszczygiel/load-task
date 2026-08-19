package com.dszczygiel.loadstask.domain.model

data class LoadFundsResultDto(
    val id: String,
    val customerId: String,
    val status: LoadStatus,
) {

    val accepted: Boolean
        get() = LoadStatus.ACCEPTED === status
}
