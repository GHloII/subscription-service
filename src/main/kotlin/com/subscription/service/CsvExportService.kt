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
            listOf(
                s.id, s.userId, s.serviceName, s.status,
                s.price, s.startDate, s.endDate, s.createdAt, s.updatedAt
            ).joinToString(",") { field -> escapeCsv(field.toString()) }
        }

        val bom = "\uFEFF"
        return "$bom$header\n$rows".toByteArray(Charsets.UTF_8)
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
