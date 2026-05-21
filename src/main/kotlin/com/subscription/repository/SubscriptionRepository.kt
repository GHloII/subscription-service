package com.subscription.repository

import com.subscription.model.Subscription
import com.subscription.model.SubscriptionStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import java.time.LocalDate
import java.util.UUID

interface SubscriptionRepository : JpaRepository<Subscription, UUID>, JpaSpecificationExecutor<Subscription> {

    fun findAllByUserId(userId: Long): List<Subscription>

    fun findAllByUserIdAndStatus(userId: Long, status: SubscriptionStatus): List<Subscription>

    fun findAllByStatusAndEndDateBefore(status: SubscriptionStatus, date: LocalDate): List<Subscription>

    fun countByStatus(status: SubscriptionStatus): Long
}
