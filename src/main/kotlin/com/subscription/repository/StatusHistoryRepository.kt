package com.subscription.repository

import com.subscription.model.StatusHistory
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface StatusHistoryRepository : JpaRepository<StatusHistory, Long> {

    fun findAllBySubscriptionIdOrderByChangedAtDesc(subscriptionId: UUID): List<StatusHistory>
}
