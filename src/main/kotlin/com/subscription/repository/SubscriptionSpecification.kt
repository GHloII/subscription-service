package com.subscription.repository

import com.subscription.dto.SubscriptionFilterParams
import com.subscription.model.Subscription
import jakarta.persistence.criteria.Predicate
import org.springframework.data.jpa.domain.Specification

object SubscriptionSpecification {

    fun fromFilter(params: SubscriptionFilterParams): Specification<Subscription> {
        return Specification { root, _, cb ->
            val predicates = mutableListOf<Predicate>()

            params.userId?.let {
                predicates.add(cb.equal(root.get<Long>("userId"), it))
            }

            params.serviceName?.let {
                predicates.add(cb.equal(root.get<String>("serviceName"), it))
            }

            params.status?.let {
                predicates.add(cb.equal(root.get<String>("status"), it.name))
            }

            params.startDateFrom?.let {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), it))
            }

            params.startDateTo?.let {
                predicates.add(cb.lessThanOrEqualTo(root.get("startDate"), it))
            }

            params.endDateFrom?.let {
                predicates.add(cb.greaterThanOrEqualTo(root.get("endDate"), it))
            }

            params.endDateTo?.let {
                predicates.add(cb.lessThanOrEqualTo(root.get("endDate"), it))
            }

            cb.and(*predicates.toTypedArray())
        }
    }
}
