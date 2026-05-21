package com.subscription.dto

import com.subscription.model.SubscriptionStatus
import java.time.LocalDate

data class SubscriptionFilterParams(
    val userId: Long? = null,
    val serviceName: String? = null,
    val status: SubscriptionStatus? = null,
    val startDateFrom: LocalDate? = null,
    val startDateTo: LocalDate? = null,
    val endDateFrom: LocalDate? = null,
    val endDateTo: LocalDate? = null,
    val page: Int = 0,
    val size: Int = 20,
    val sortBy: String = "createdAt",
    val sortDirection: String = "desc"
)
