package com.subscription.dto

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Статистика по подпискам")
data class SubscriptionStatistics(
    @Schema(description = "Всего подписок", example = "150")
    val total: Long,
    @Schema(description = "Активных", example = "80")
    val active: Long,
    @Schema(description = "На паузе", example = "20")
    val paused: Long,
    @Schema(description = "Отменённых", example = "30")
    val cancelled: Long,
    @Schema(description = "Истёкших", example = "20")
    val expired: Long
)
