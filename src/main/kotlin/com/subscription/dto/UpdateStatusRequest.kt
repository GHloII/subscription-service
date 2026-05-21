package com.subscription.dto

import com.subscription.model.SubscriptionStatus
import jakarta.validation.constraints.NotNull

data class UpdateStatusRequest(

    @field:NotNull(message = "status is required")
    val status: SubscriptionStatus,

    val reason: String? = null
)
