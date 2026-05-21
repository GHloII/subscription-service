package com.subscription.dto

import com.subscription.model.SubscriptionStatus
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotNull

@Schema(description = "Запрос на изменение статуса подписки")
data class UpdateStatusRequest(

    @field:NotNull(message = "status is required")
    @Schema(description = "Новый статус", example = "PAUSED", enumAsRef = true)
    val status: SubscriptionStatus,

    @Schema(description = "Причина изменения", example = "Уехал в отпуск", required = false)
    val reason: String? = null
)
