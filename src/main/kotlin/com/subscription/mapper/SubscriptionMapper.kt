package com.subscription.mapper

import com.subscription.dto.CreateSubscriptionRequest
import com.subscription.dto.StatusHistoryResponse
import com.subscription.dto.SubscriptionResponse
import com.subscription.model.StatusHistory
import com.subscription.model.Subscription
import com.subscription.model.SubscriptionStatus

fun CreateSubscriptionRequest.toEntity(): Subscription {
    return Subscription(
        userId = requireNotNull(this.userId) { "userId is required" },
        serviceName = this.serviceName,
        price = requireNotNull(this.price) { "price is required" },
        startDate = requireNotNull(this.startDate) { "startDate is required" },
        endDate = requireNotNull(this.endDate) { "endDate is required" },
        status = SubscriptionStatus.ACTIVE
    )
}

fun Subscription.toResponse(): SubscriptionResponse {
    return SubscriptionResponse(
        id = requireNotNull(this.id) { "Subscription id must not be null" },
        userId = this.userId,
        serviceName = this.serviceName,
        status = this.status,
        price = this.price,
        startDate = this.startDate,
        endDate = this.endDate,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}

fun StatusHistory.toResponse(): StatusHistoryResponse {
    return StatusHistoryResponse(
        id = requireNotNull(this.id) { "StatusHistory id must not be null" },
        subscriptionId = this.subscriptionId,
        previousStatus = this.previousStatus,
        newStatus = this.newStatus,
        changedAt = this.changedAt,
        reason = this.reason
    )
}
