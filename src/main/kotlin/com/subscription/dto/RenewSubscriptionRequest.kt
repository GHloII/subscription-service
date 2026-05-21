package com.subscription.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Future
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDate

@Schema(description = "Запрос на продление подписки")
data class RenewSubscriptionRequest(

    @field:NotNull(message = "newEndDate is required")
    @field:Future(message = "newEndDate must be in the future")
    @Schema(description = "Новая дата окончания", example = "2026-12-31")
    val newEndDate: LocalDate,

    @field:Positive(message = "newPrice must be positive")
    @Schema(description = "Новая цена (если изменилась)", example = "19.99", required = false)
    val newPrice: BigDecimal? = null
)
