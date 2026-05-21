package com.subscription.service

import com.subscription.dto.StatusHistoryResponse
import com.subscription.mapper.toResponse
import com.subscription.model.StatusHistory
import com.subscription.model.SubscriptionStatus
import com.subscription.repository.StatusHistoryRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class StatusHistoryService(
    private val statusHistoryRepository: StatusHistoryRepository
) {

    fun saveStatusChange(
        subscriptionId: UUID,
        previousStatus: SubscriptionStatus?,
        newStatus: SubscriptionStatus,
        reason: String? = null
    ) {
        val entry = StatusHistory(
            subscriptionId = subscriptionId,
            previousStatus = previousStatus,
            newStatus = newStatus,
            reason = reason
        )
        statusHistoryRepository.save(entry)
    }

    fun getBySubscriptionId(subscriptionId: UUID): List<StatusHistoryResponse> {
        return statusHistoryRepository
            .findAllBySubscriptionIdOrderByChangedAtDesc(subscriptionId)
            .map { it.toResponse() }
    }
}
