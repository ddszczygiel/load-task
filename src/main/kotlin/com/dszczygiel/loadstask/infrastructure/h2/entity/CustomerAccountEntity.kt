package com.dszczygiel.loadstask.infrastructure.h2.entity

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDateTime

@Table("customer_account")
data class CustomerAccountEntity(
    @Id
    val id: Long? = null,

    @Column("customer_id")
    val customerId: String,

    @Column("amount")
    val amount: BigDecimal,

    @Column("created_at")
    val createdAt: LocalDateTime,

    @Column("updated_at")
    val updatedAt: LocalDateTime,

    @Column("version")
    val version: Long,
)
