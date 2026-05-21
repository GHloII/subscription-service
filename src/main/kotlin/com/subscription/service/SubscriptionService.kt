package com.subscription.service

import com.subscription.dto.CreateSubscriptionRequest
import com.subscription.dto.RenewSubscriptionRequest
import com.subscription.dto.SubscriptionFilterParams
import com.subscription.dto.SubscriptionResponse
import com.subscription.dto.SubscriptionStatistics
import com.subscription.dto.UpdateStatusRequest
import com.subscription.mapper.toEntity
import com.subscription.mapper.toResponse
import com.subscription.model.Subscription
import com.subscription.model.SubscriptionStatus
import com.subscription.repository.SubscriptionRepository
import com.subscription.repository.SubscriptionSpecification
import jakarta.persistence.EntityNotFoundException
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID

@Service
class SubscriptionService(
    private val subscriptionRepository: SubscriptionRepository,
    private val statusHistoryService: StatusHistoryService
) {

    @Transactional
    fun create(request: CreateSubscriptionRequest): SubscriptionResponse {
        val startDate = requireNotNull(request.startDate) { "startDate is required" }
        val endDate = requireNotNull(request.endDate) { "endDate is required" }

        require(endDate.isAfter(startDate)) {
            "endDate must be after startDate"
        }
        require(!startDate.isBefore(LocalDate.now())) {
            "startDate must not be in the past"
        }

        val subscription = request.toEntity()
        val saved = subscriptionRepository.save(subscription)

        statusHistoryService.saveStatusChange(
            subscriptionId = requireNotNull(saved.id) { "Saved subscription must have an id" },
            previousStatus = null,
            newStatus = SubscriptionStatus.ACTIVE,
            reason = "Subscription created"
        )

        return saved.toResponse()
    }

    fun getById(id: UUID): SubscriptionResponse {
        val subscription = findOrThrow(id)
        return subscription.toResponse()
    }

    fun getAll(params: SubscriptionFilterParams): Page<SubscriptionResponse> {
        val sort = Sort.by(
            if (params.sortDirection.equals("asc", ignoreCase = true)) Sort.Direction.ASC
            else Sort.Direction.DESC,
            params.sortBy
        )
        val pageable = PageRequest.of(params.page, params.size, sort)
        val spec = SubscriptionSpecification.fromFilter(params)

        return subscriptionRepository.findAll(spec, pageable).map { it.toResponse() }
    }

    fun getActiveByUserId(userId: Long): List<SubscriptionResponse> {
        return subscriptionRepository
            .findAllByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
            .map { it.toResponse() }
    }

    @Transactional
    fun updateStatus(id: UUID, request: UpdateStatusRequest): SubscriptionResponse {
        val subscription = findOrThrow(id)
        val previousStatus = subscription.status

        if (!previousStatus.canTransitionTo(request.status)) {
            throw IllegalStateException(
                "Cannot transition from $previousStatus to ${request.status}"
            )
        }

        subscription.status = request.status
        val saved = subscriptionRepository.save(subscription)

        statusHistoryService.saveStatusChange(
            subscriptionId = requireNotNull(saved.id) { "Saved subscription must have an id" },
            previousStatus = previousStatus,
            newStatus = request.status,
            reason = request.reason
        )

        return saved.toResponse()
    }

    @Transactional
    fun pause(id: UUID): SubscriptionResponse {
        return updateStatus(id, UpdateStatusRequest(status = SubscriptionStatus.PAUSED, reason = "Paused by user"))
    }

    @Transactional
    fun cancel(id: UUID): SubscriptionResponse {
        return updateStatus(id, UpdateStatusRequest(status = SubscriptionStatus.CANCELLED, reason = "Cancelled by user"))
    }

    @Transactional
    fun renew(id: UUID, request: RenewSubscriptionRequest): SubscriptionResponse {
        val subscription = findOrThrow(id)

        if (subscription.status != SubscriptionStatus.EXPIRED) {
            throw IllegalStateException("Only EXPIRED subscriptions can be renewed")
        }

        val previousStatus = subscription.status
        subscription.endDate = request.newEndDate
        subscription.status = SubscriptionStatus.ACTIVE

        if (request.newPrice != null) {
            subscription.price = request.newPrice
        }

        val saved = subscriptionRepository.save(subscription)

        statusHistoryService.saveStatusChange(
            subscriptionId = requireNotNull(saved.id) { "Saved subscription must have an id" },
            previousStatus = previousStatus,
            newStatus = SubscriptionStatus.ACTIVE,
            reason = "Renewed until ${request.newEndDate}"
        )

        return saved.toResponse()
    }

    @Transactional
    fun expireOverdue() {
        val today = LocalDate.now()
        val expired = subscriptionRepository.findAllByStatusAndEndDateBefore(SubscriptionStatus.ACTIVE, today)

        expired.forEach { subscription ->
            subscription.status = SubscriptionStatus.EXPIRED
        }
        subscriptionRepository.saveAll(expired)

        expired.forEach { subscription ->
            statusHistoryService.saveStatusChange(
                subscriptionId = requireNotNull(subscription.id) { "Subscription must have an id" },
                previousStatus = SubscriptionStatus.ACTIVE,
                newStatus = SubscriptionStatus.EXPIRED,
                reason = "Expired automatically"
            )
        }
    }

    fun getStatistics(): SubscriptionStatistics {
        return SubscriptionStatistics(
            total = subscriptionRepository.count(),
            active = subscriptionRepository.countByStatus(SubscriptionStatus.ACTIVE),
            paused = subscriptionRepository.countByStatus(SubscriptionStatus.PAUSED),
            cancelled = subscriptionRepository.countByStatus(SubscriptionStatus.CANCELLED),
            expired = subscriptionRepository.countByStatus(SubscriptionStatus.EXPIRED)
        )
    }

    private fun findOrThrow(id: UUID): Subscription {
        return subscriptionRepository.findById(id)
            .orElseThrow { EntityNotFoundException("Subscription with id $id not found") }
    }
}
