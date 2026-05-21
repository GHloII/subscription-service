package com.subscription.controller

import com.subscription.dto.CreateSubscriptionRequest
import com.subscription.dto.RenewSubscriptionRequest
import com.subscription.dto.SubscriptionFilterParams
import com.subscription.dto.SubscriptionResponse
import com.subscription.dto.StatusHistoryResponse
import com.subscription.dto.SubscriptionStatistics
import com.subscription.dto.UpdateStatusRequest
import com.subscription.model.SubscriptionStatus
import com.subscription.service.CsvExportService
import com.subscription.service.StatusHistoryService
import com.subscription.service.SubscriptionService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/api/subscriptions")
@Tag(name = "Subscriptions", description = "Управление подписками пользователей")
class SubscriptionController(
    private val subscriptionService: SubscriptionService,
    private val statusHistoryService: StatusHistoryService,
    private val csvExportService: CsvExportService
) {

    @Operation(summary = "Создать подписку", description = "Создает новую подписку со статусом ACTIVE")
    @PostMapping
    fun create(@Valid @RequestBody request: CreateSubscriptionRequest): ResponseEntity<SubscriptionResponse> {
        val response = subscriptionService.create(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @Operation(summary = "Получить подписку по ID")
    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): ResponseEntity<SubscriptionResponse> {
        return ResponseEntity.ok(subscriptionService.getById(id))
    }

    @Operation(summary = "Список подписок", description = "Возвращает подписки с фильтрацией, сортировкой и пагинацией")
    @GetMapping
    fun getAll(
        @Parameter(description = "ID пользователя") @RequestParam(required = false) userId: Long?,
        @Parameter(description = "Название сервиса") @RequestParam(required = false) serviceName: String?,
        @Parameter(description = "Статус подписки") @RequestParam(required = false) status: SubscriptionStatus?,
        @Parameter(description = "Дата начала от") @RequestParam(required = false) startDateFrom: LocalDate?,
        @Parameter(description = "Дата начала до") @RequestParam(required = false) startDateTo: LocalDate?,
        @Parameter(description = "Дата окончания от") @RequestParam(required = false) endDateFrom: LocalDate?,
        @Parameter(description = "Дата окончания до") @RequestParam(required = false) endDateTo: LocalDate?,
        @Parameter(description = "Номер страницы (с 0)") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "Размер страницы") @RequestParam(defaultValue = "20") size: Int,
        @Parameter(description = "Поле сортировки") @RequestParam(defaultValue = "createdAt") sortBy: String,
        @Parameter(description = "Направление: asc/desc") @RequestParam(defaultValue = "desc") sortDirection: String
    ): ResponseEntity<Page<SubscriptionResponse>> {
        val params = SubscriptionFilterParams(
            userId = userId,
            serviceName = serviceName,
            status = status,
            startDateFrom = startDateFrom,
            startDateTo = startDateTo,
            endDateFrom = endDateFrom,
            endDateTo = endDateTo,
            page = page,
            size = size,
            sortBy = sortBy,
            sortDirection = sortDirection
        )
        return ResponseEntity.ok(subscriptionService.getAll(params))
    }

    @Operation(summary = "Изменить статус", description = "Переводит подписку в указанный статус с проверкой допустимости перехода")
    @PatchMapping("/{id}/status")
    fun updateStatus(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateStatusRequest
    ): ResponseEntity<SubscriptionResponse> {
        return ResponseEntity.ok(subscriptionService.updateStatus(id, request))
    }

    @Operation(summary = "Приостановить подписку", description = "Переводит ACTIVE -> PAUSED")
    @PostMapping("/{id}/pause")
    fun pause(@PathVariable id: UUID): ResponseEntity<SubscriptionResponse> {
        return ResponseEntity.ok(subscriptionService.pause(id))
    }

    @Operation(summary = "Отменить подписку", description = "Переводит в CANCELLED (необратимо)")
    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: UUID): ResponseEntity<SubscriptionResponse> {
        return ResponseEntity.ok(subscriptionService.cancel(id))
    }

    @Operation(summary = "Продлить подписку", description = "Возобновляет подписку с новой датой окончания")
    @PostMapping("/{id}/renew")
    fun renew(
        @PathVariable id: UUID,
        @Valid @RequestBody request: RenewSubscriptionRequest
    ): ResponseEntity<SubscriptionResponse> {
        return ResponseEntity.ok(subscriptionService.renew(id, request))
    }

    @Operation(summary = "История статусов", description = "Возвращает все изменения статуса подписки")
    @GetMapping("/{id}/history")
    fun getHistory(@PathVariable id: UUID): ResponseEntity<List<StatusHistoryResponse>> {
        return ResponseEntity.ok(statusHistoryService.getBySubscriptionId(id))
    }

    @Operation(summary = "Активные подписки пользователя")
    @GetMapping("/users/{userId}/active")
    fun getActiveByUser(@PathVariable userId: Long): ResponseEntity<List<SubscriptionResponse>> {
        return ResponseEntity.ok(subscriptionService.getActiveByUserId(userId))
    }

    @Operation(summary = "Статистика подписок", description = "Количество подписок по каждому статусу")
    @GetMapping("/statistics")
    fun getStatistics(): ResponseEntity<SubscriptionStatistics> {
        return ResponseEntity.ok(subscriptionService.getStatistics())
    }

    @Operation(summary = "Экспорт в CSV", description = "Скачать список всех подписок в формате CSV")
    @GetMapping("/export/csv", produces = ["text/csv"])
    fun exportCsv(): ResponseEntity<ByteArray> {
        val csv = csvExportService.exportAllToCsv()
        return ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=subscriptions.csv")
            .header("Content-Type", "text/csv")
            .body(csv)
    }
}
