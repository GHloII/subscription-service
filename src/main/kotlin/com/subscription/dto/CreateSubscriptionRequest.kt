package com.subscription.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDate

@Schema(description = "Запрос на создание подписки")
data class CreateSubscriptionRequest(

    @field:NotNull(message = "userId is required")
    @Schema(description = "ID пользователя", example = "1")
    val userId: Long? = null,

    @field:NotBlank(message = "serviceName must not be blank")
    @Schema(description = "Название сервиса", example = "Netflix")
    val serviceName: String = "",

    @field:NotNull(message = "price is required")
    @field:Positive(message = "price must be positive")
    @Schema(description = "Стоимость подписки", example = "15.99")
    val price: BigDecimal? = null,

    @field:NotNull(message = "startDate is required")
    @Schema(description = "Дата начала", example = "2025-01-01")
    val startDate: LocalDate? = null,

    @field:NotNull(message = "endDate is required")
    @Schema(description = "Дата окончания", example = "2025-12-31")
    val endDate: LocalDate? = null
)
