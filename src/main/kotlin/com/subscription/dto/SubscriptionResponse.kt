package com.subscription.dto

import com.subscription.model.SubscriptionStatus
import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Schema(description = "Информация о подписке")
data class SubscriptionResponse(
    @Schema(description = "ID подписки", example = "550e8400-e29b-41d4-a716-446655440000")
    val id: UUID,
    @Schema(description = "ID пользователя", example = "1")
    val userId: Long,
    @Schema(description = "Название сервиса", example = "Netflix")
    val serviceName: String,
    @Schema(description = "Текущий статус", example = "ACTIVE")
    val status: SubscriptionStatus,
    @Schema(description = "Стоимость", example = "15.99")
    val price: BigDecimal,
    @Schema(description = "Дата начала", example = "2025-01-01")
    val startDate: LocalDate,
    @Schema(description = "Дата окончания", example = "2025-12-31")
    val endDate: LocalDate,
    @Schema(description = "Дата создания")
    val createdAt: Instant,
    @Schema(description = "Дата обновления")
    val updatedAt: Instant
)
