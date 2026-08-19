package com.dszczygiel.loadstask.infrastructure.h2

import com.dszczygiel.loadstask.infrastructure.h2.entity.CustomerAccountEntity
import org.springframework.data.repository.kotlin.CoroutineCrudRepository

interface CustomerAccountSpringRepository : CoroutineCrudRepository<CustomerAccountEntity, Long> {

    suspend fun findByCustomerId(customerId: String): CustomerAccountEntity?
}
