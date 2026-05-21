package com.subscription.service

import com.subscription.model.Notification
import com.subscription.model.SubscriptionStatus
import com.subscription.repository.NotificationRepository
import com.subscription.repository.SubscriptionRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDate

@Service
class NotificationService(
    private val notificationRepository: NotificationRepository,
    private val subscriptionRepository: SubscriptionRepository
) {

    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun createExpirationReminders(daysBeforeExpiry: Long = 3) {
        val warningDate = LocalDate.now().plusDays(daysBeforeExpiry)

        val expiringSoon = subscriptionRepository.findAllByStatusAndEndDateBefore(
            SubscriptionStatus.ACTIVE, warningDate.plusDays(1)
        ).filter { it.endDate.isAfter(LocalDate.now()) }

        expiringSoon.forEach { subscription ->
            val subId = requireNotNull(subscription.id) { "Subscription must have an id" }
            if (notificationRepository.existsBySubscriptionIdAndSentFalse(subId)) {
                return@forEach
            }
            val notification = Notification(
                subscriptionId = subId,
                message = "Подписка '${subscription.serviceName}' истекает ${subscription.endDate}"
            )
            notificationRepository.save(notification)
            log.info("Created reminder for subscription ${subscription.id}, expires ${subscription.endDate}")
        }
    }

    @Transactional
    fun processUnsent() {
        val unsent = notificationRepository.findAllBySentFalse()
        unsent.forEach { notification ->
            // Здесь была бы отправка (email, push и т.д.)
            notification.sent = true
            notification.sentAt = Instant.now()
            notificationRepository.save(notification)
            log.info("Sent notification ${notification.id} for subscription ${notification.subscriptionId}")
        }
    }
}
