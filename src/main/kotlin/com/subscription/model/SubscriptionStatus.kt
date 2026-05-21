package com.subscription.model

enum class SubscriptionStatus {
    ACTIVE,
    PAUSED,
    CANCELLED,
    EXPIRED;

    fun canTransitionTo(target: SubscriptionStatus): Boolean {
        return when (this) {
            ACTIVE -> target in listOf(PAUSED, CANCELLED, EXPIRED)
            PAUSED -> target in listOf(ACTIVE, CANCELLED)
            CANCELLED -> false
            EXPIRED -> false
        }
    }
}
