package com.subscription.scheduler

import com.subscription.service.NotificationService
import com.subscription.service.SubscriptionService
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class SubscriptionScheduler(
    private val subscriptionService: SubscriptionService,
    private val notificationService: NotificationService
) {

    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(cron = "\${app.scheduler.expire-cron}")
    fun processExpiredSubscriptions() {
        log.info("Running scheduled task: expire overdue subscriptions")
        subscriptionService.expireOverdue()
        log.info("Scheduled task completed")
    }

    @Scheduled(cron = "\${app.scheduler.notify-cron}")
    fun sendExpirationReminders() {
        log.info("Running scheduled task: create expiration reminders")
        notificationService.createExpirationReminders()
        notificationService.processUnsent()
        log.info("Notification task completed")
    }
}
