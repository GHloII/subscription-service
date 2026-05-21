package com.subscription.repository

import com.subscription.model.Notification
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface NotificationRepository : JpaRepository<Notification, Long> {

    fun findAllBySubscriptionId(subscriptionId: UUID): List<Notification>

    fun findAllBySentFalse(): List<Notification>

    fun existsBySubscriptionIdAndSentFalse(subscriptionId: UUID): Boolean
}
