package com.subscription.dto

import com.subscription.model.SubscriptionStatus
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class SubscriptionResponse(
    val id: UUID,
    val userId: Long,
    val serviceName: String,
    val status: SubscriptionStatus,
    val price: BigDecimal,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val createdAt: Instant,
    val updatedAt: Instant
)
