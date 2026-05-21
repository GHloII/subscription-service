package com.subscription.dto

import com.subscription.model.SubscriptionStatus
import java.time.Instant
import java.util.UUID

data class StatusHistoryResponse(
    val id: Long,
    val subscriptionId: UUID,
    val previousStatus: SubscriptionStatus?,
    val newStatus: SubscriptionStatus,
    val changedAt: Instant,
    val reason: String?
)
