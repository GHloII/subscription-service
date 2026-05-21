package com.subscription.dto

import jakarta.validation.constraints.Future
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDate

data class RenewSubscriptionRequest(

    @field:NotNull(message = "newEndDate is required")
    @field:Future(message = "newEndDate must be in the future")
    val newEndDate: LocalDate,

    @field:Positive(message = "newPrice must be positive")
    val newPrice: BigDecimal? = null
)
