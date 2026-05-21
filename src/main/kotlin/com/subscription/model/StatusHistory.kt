package com.subscription.model

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "status_history")
class StatusHistory(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null,

    @Column(name = "subscription_id", nullable = false)
    var subscriptionId: UUID,

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status")
    var previousStatus: SubscriptionStatus? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false)
    var newStatus: SubscriptionStatus,

    @Column(name = "changed_at", nullable = false)
    var changedAt: Instant = Instant.now(),

    @Column(name = "reason")
    var reason: String? = null
)
