package com.subscription.scheduler

import com.subscription.service.SubscriptionService
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class SubscriptionScheduler(
    private val subscriptionService: SubscriptionService
) {

    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(cron = "\${app.scheduler.expire-cron}")
    fun processExpiredSubscriptions() {
        log.info("Running scheduled task: expire overdue subscriptions")
        subscriptionService.expireOverdue()
        log.info("Scheduled task completed")
    }
}
