package com.subscription.service

import com.subscription.dto.CreateSubscriptionRequest
import com.subscription.dto.UpdateStatusRequest
import com.subscription.model.Subscription
import com.subscription.model.SubscriptionStatus
import com.subscription.repository.SubscriptionRepository
import jakarta.persistence.EntityNotFoundException
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.math.BigDecimal
import java.time.LocalDate
import java.util.Optional
import java.util.UUID

@ExtendWith(MockitoExtension::class)
class SubscriptionServiceTest {

    @Mock
    lateinit var subscriptionRepository: SubscriptionRepository

    @Mock
    lateinit var statusHistoryService: StatusHistoryService

    @InjectMocks
    lateinit var subscriptionService: SubscriptionService

    @Test
    fun `create should save subscription and return response`() {
        val request = CreateSubscriptionRequest(
            userId = 1L,
            serviceName = "Netflix",
            price = BigDecimal("15.99"),
            startDate = LocalDate.of(2025, 1, 1),
            endDate = LocalDate.of(2025, 12, 31)
        )

        val saved = Subscription(
            id = UUID.randomUUID(),
            userId = 1L,
            serviceName = "Netflix",
            price = BigDecimal("15.99"),
            startDate = LocalDate.of(2025, 1, 1),
            endDate = LocalDate.of(2025, 12, 31)
        )

        whenever(subscriptionRepository.save(any<Subscription>())).thenReturn(saved)

        val response = subscriptionService.create(request)

        assertEquals("Netflix", response.serviceName)
        assertEquals(SubscriptionStatus.ACTIVE, response.status)
        verify(subscriptionRepository).save(any<Subscription>())
        verify(statusHistoryService).saveStatusChange(
            subscriptionId = saved.id!!,
            previousStatus = null,
            newStatus = SubscriptionStatus.ACTIVE,
            reason = "Subscription created"
        )
    }

    @Test
    fun `create should throw when endDate is before startDate`() {
        val request = CreateSubscriptionRequest(
            userId = 1L,
            serviceName = "Netflix",
            price = BigDecimal("15.99"),
            startDate = LocalDate.of(2025, 12, 31),
            endDate = LocalDate.of(2025, 1, 1)
        )

        assertThrows<IllegalArgumentException> {
            subscriptionService.create(request)
        }
    }

    @Test
    fun `getById should throw when subscription not found`() {
        val id = UUID.randomUUID()
        whenever(subscriptionRepository.findById(id)).thenReturn(Optional.empty())

        assertThrows<EntityNotFoundException> {
            subscriptionService.getById(id)
        }
    }

    @Test
    fun `updateStatus should throw on invalid transition`() {
        val id = UUID.randomUUID()
        val subscription = Subscription(
            id = id,
            userId = 1L,
            serviceName = "Netflix",
            price = BigDecimal("15.99"),
            startDate = LocalDate.of(2025, 1, 1),
            endDate = LocalDate.of(2025, 12, 31),
            status = SubscriptionStatus.CANCELLED
        )

        whenever(subscriptionRepository.findById(id)).thenReturn(Optional.of(subscription))

        val request = UpdateStatusRequest(status = SubscriptionStatus.ACTIVE)

        val exception = assertThrows<IllegalStateException> {
            subscriptionService.updateStatus(id, request)
        }

        assertTrue(exception.message!!.contains("Cannot transition"))
    }

    @Test
    fun `updateStatus should succeed on valid transition`() {
        val id = UUID.randomUUID()
        val subscription = Subscription(
            id = id,
            userId = 1L,
            serviceName = "Netflix",
            price = BigDecimal("15.99"),
            startDate = LocalDate.of(2025, 1, 1),
            endDate = LocalDate.of(2025, 12, 31),
            status = SubscriptionStatus.ACTIVE
        )

        whenever(subscriptionRepository.findById(id)).thenReturn(Optional.of(subscription))
        whenever(subscriptionRepository.save(any<Subscription>())).thenReturn(subscription)

        val response = subscriptionService.updateStatus(
            id, UpdateStatusRequest(status = SubscriptionStatus.PAUSED, reason = "Vacation")
        )

        assertEquals(SubscriptionStatus.PAUSED, response.status)
    }
}
