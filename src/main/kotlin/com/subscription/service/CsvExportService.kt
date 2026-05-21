package com.subscription.service

import com.subscription.repository.SubscriptionRepository
import org.springframework.stereotype.Service

@Service
class CsvExportService(
    private val subscriptionRepository: SubscriptionRepository
) {

    fun exportAllToCsv(): ByteArray {
        val subscriptions = subscriptionRepository.findAll()
        val header = "id,userId,serviceName,status,price,startDate,endDate,createdAt,updatedAt"

        val rows = subscriptions.joinToString("\n") { s ->
            "${s.id},${s.userId},${s.serviceName},${s.status},${s.price},${s.startDate},${s.endDate},${s.createdAt},${s.updatedAt}"
        }

        return "$header\n$rows".toByteArray(Charsets.UTF_8)
    }
}
