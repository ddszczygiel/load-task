package com.dszczygiel.loadstask.infrastructure.h2.entity

import com.dszczygiel.loadstask.domain.aux.TimeProvider
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("processed_load")
data class ProcessedLoadEntity(
    @Id
    val id: Long? = null,

    @Column("customer_id")
    val customerId: String,

    @Column("load_id")
    val loadId: String,

    @Column("created_at")
    val createdAt: LocalDateTime = TimeProvider.dateTime(),
)
