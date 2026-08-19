package com.dszczygiel.loadstask.domain

import com.dszczygiel.loadstask.domain.model.CustomerAccount

interface CustomerAccountRepository {

    suspend fun getCustomerAccount(customerId: String): CustomerAccount?

    suspend fun updateCustomerAccount(customerAccount: CustomerAccount)
}
