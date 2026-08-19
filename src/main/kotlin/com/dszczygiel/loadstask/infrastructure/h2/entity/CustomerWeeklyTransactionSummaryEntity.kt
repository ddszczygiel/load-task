package com.dszczygiel.loadstask.infrastructure.h2.entity

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDateTime

@Table("customer_weekly_transaction_summary")
data class CustomerWeeklyTransactionSummaryEntity(
    @Id
    val id: Long? = null,

    @Column("customer_id")
    val customerId: String,

    @Column("week_start")
    val weekStart: LocalDateTime,

    @Column("week_end")
    val weekEnd: LocalDateTime,

    @Column("total_load_amount")
    val totalLoadAmount: BigDecimal,

    @Column("number_of_loads")
    val numberOfLoads: Int,

    @Column("created_at")
    val createdAt: LocalDateTime,

    @Column("updated_at")
    val updatedAt: LocalDateTime,

    @Column("version")
    val version: Long,
)
