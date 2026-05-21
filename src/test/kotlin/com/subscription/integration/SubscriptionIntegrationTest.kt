package com.subscription.integration

import com.fasterxml.jackson.databind.ObjectMapper
import com.subscription.dto.CreateSubscriptionRequest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.math.BigDecimal
import java.time.LocalDate

@SpringBootTest(properties = ["app.scheduler.expire-cron=-", "app.scheduler.notify-cron=-"])
@AutoConfigureMockMvc
@Testcontainers
class SubscriptionIntegrationTest {

    companion object {
        @Container
        val postgres = PostgreSQLContainer("postgres:16-alpine")

        @JvmStatic
        @DynamicPropertySource
        fun configureProperties(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url", postgres::getJdbcUrl)
            registry.add("spring.datasource.username", postgres::getUsername)
            registry.add("spring.datasource.password", postgres::getPassword)
        }
    }

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @Test
    fun `full lifecycle - create, get, pause, cancel`() {
        val request = CreateSubscriptionRequest(
            userId = 1L,
            serviceName = "Netflix",
            price = BigDecimal("15.99"),
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusYears(1)
        )

        val createResult = mockMvc.perform(
            post("/api/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andReturn()

        val id = objectMapper.readTree(createResult.response.contentAsString)["id"].asText()

        mockMvc.perform(get("/api/subscriptions/$id"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.serviceName").value("Netflix"))

        mockMvc.perform(post("/api/subscriptions/$id/pause"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("PAUSED"))

        mockMvc.perform(post("/api/subscriptions/$id/cancel"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("CANCELLED"))

        mockMvc.perform(get("/api/subscriptions/$id/history"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(3))
    }
}
