package com.subscription.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDate

data class CreateSubscriptionRequest(

    @field:NotNull(message = "userId is required")
    val userId: Long,

    @field:NotBlank(message = "serviceName must not be blank")
    val serviceName: String,

    @field:NotNull(message = "price is required")
    @field:Positive(message = "price must be positive")
    val price: BigDecimal,

    @field:NotNull(message = "startDate is required")
    val startDate: LocalDate,

    @field:NotNull(message = "endDate is required")
    val endDate: LocalDate
)
