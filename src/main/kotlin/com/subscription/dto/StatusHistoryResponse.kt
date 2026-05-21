package com.subscription.dto

import com.subscription.model.SubscriptionStatus
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

@Schema(description = "Запись истории изменения статуса")
data class StatusHistoryResponse(
    @Schema(description = "ID записи", example = "1")
    val id: Long,
    @Schema(description = "ID подписки", example = "550e8400-e29b-41d4-a716-446655440000")
    val subscriptionId: UUID,
    @Schema(description = "Предыдущий статус", example = "ACTIVE")
    val previousStatus: SubscriptionStatus?,
    @Schema(description = "Новый статус", example = "PAUSED")
    val newStatus: SubscriptionStatus,
    @Schema(description = "Время изменения")
    val changedAt: Instant,
    @Schema(description = "Причина изменения", example = "Уехал в отпуск")
    val reason: String?
)
