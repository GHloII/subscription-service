package com.subscription.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.subscription.dto.CreateSubscriptionRequest
import com.subscription.dto.SubscriptionResponse
import com.subscription.model.SubscriptionStatus
import com.subscription.service.CsvExportService
import com.subscription.service.StatusHistoryService
import com.subscription.service.SubscriptionService
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@WebMvcTest(SubscriptionController::class)
class SubscriptionControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @MockitoBean
    lateinit var subscriptionService: SubscriptionService

    @MockitoBean
    lateinit var statusHistoryService: StatusHistoryService

    @MockitoBean
    lateinit var csvExportService: CsvExportService

    @Test
    fun `POST create should return 201`() {
        val request = CreateSubscriptionRequest(
            userId = 1L,
            serviceName = "Netflix",
            price = BigDecimal("15.99"),
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusYears(1)
        )

        val response = SubscriptionResponse(
            id = UUID.randomUUID(),
            userId = 1L,
            serviceName = "Netflix",
            status = SubscriptionStatus.ACTIVE,
            price = BigDecimal("15.99"),
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusYears(1),
            createdAt = Instant.now(),
            updatedAt = Instant.now()
        )

        whenever(subscriptionService.create(any())).thenReturn(response)

        mockMvc.perform(
            post("/api/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.serviceName").value("Netflix"))
            .andExpect(jsonPath("$.status").value("ACTIVE"))
    }

    @Test
    fun `POST create should return 400 when serviceName is blank`() {
        val json = """{"userId": 1, "serviceName": "", "price": 15.99, "startDate": "${LocalDate.now()}", "endDate": "${LocalDate.now().plusYears(1)}"}"""

        mockMvc.perform(
            post("/api/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `GET by id should return 200`() {
        val id = UUID.randomUUID()
        val response = SubscriptionResponse(
            id = id,
            userId = 1L,
            serviceName = "Spotify",
            status = SubscriptionStatus.ACTIVE,
            price = BigDecimal("9.99"),
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusMonths(6),
            createdAt = Instant.now(),
            updatedAt = Instant.now()
        )

        whenever(subscriptionService.getById(id)).thenReturn(response)

        mockMvc.perform(get("/api/subscriptions/$id"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.serviceName").value("Spotify"))
    }
}
