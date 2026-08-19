package com.dszczygiel.loadstask.infrastructure.h2

import com.dszczygiel.loadstask.domain.CustomerAccountRepository
import com.dszczygiel.loadstask.domain.model.CustomerAccount
import com.dszczygiel.loadstask.infrastructure.h2.entity.CustomerAccountEntity
import org.springframework.stereotype.Repository

@Repository
class CustomerAccountRepositoryImpl(
    private val customerAccountSpringRepository: CustomerAccountSpringRepository,
) : CustomerAccountRepository {

    override suspend fun getCustomerAccount(customerId: String): CustomerAccount? =
        customerAccountSpringRepository.findByCustomerId(customerId)?.toDomain()

    override suspend fun updateCustomerAccount(customerAccount: CustomerAccount) {
        customerAccountSpringRepository.save(customerAccount.toEntity())
    }

    private fun CustomerAccountEntity.toDomain(): CustomerAccount =
        CustomerAccount(
            id = id ?: CustomerAccount.NewId,
            customerId = customerId,
            amount = amount,
            createdAt = createdAt,
            updatedAt = updatedAt,
            version = version,
        )

    private fun CustomerAccount.toEntity(): CustomerAccountEntity =
        CustomerAccountEntity(
            id = id.takeUnless { it == CustomerAccount.NewId },
            customerId = customerId,
            amount = amount,
            createdAt = createdAt,
            updatedAt = updatedAt,
            version = version,
        )
}
