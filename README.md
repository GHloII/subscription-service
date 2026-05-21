# Subscription Service

REST API сервис для управления подписками пользователей.

## Технологии

- **Kotlin 2.0** + **Spring Boot 3.4**
- **Spring Data JPA** + **PostgreSQL**
- **Liquibase** — миграции БД
- **SpringDoc OpenAPI** — Swagger UI документация
- **Docker Compose** — запуск окружения
- **JUnit 5** + **Mockito** — unit-тесты
- **Testcontainers** — интеграционные тесты

## Быстрый старт

### Требования

- Docker Desktop (запущен)
- **JDK 21** (для локальной сборки и запуска тестов)

Проверка версии Java:
```bash
java -version
```

Если JDK 21 не установлен, можно установить через SDKMAN:
```bash
sdk install java 21.0.1-tem
```

### Запуск через Docker

```bash
cd docker
docker-compose up --build
```

Приложение будет доступно на `http://localhost:8080`

### Swagger UI

```
http://localhost:8080/swagger-ui.html
```

Интерактивная документация — можно отправлять запросы прямо из браузера.

### Остановка

```bash
docker-compose down
```

Для полной очистки (включая данные БД):

```bash
docker-compose down -v
```

## API Endpoints

| Метод | Путь | Описание |
|-------|------|----------|
| POST | `/api/subscriptions` | Создать подписку |
| GET | `/api/subscriptions/{id}` | Получить по ID |
| GET | `/api/subscriptions` | Список с фильтрами и пагинацией |
| PATCH | `/api/subscriptions/{id}/status` | Изменить статус |
| POST | `/api/subscriptions/{id}/pause` | Приостановить |
| POST | `/api/subscriptions/{id}/cancel` | Отменить |
| POST | `/api/subscriptions/{id}/renew` | Продлить |
| GET | `/api/subscriptions/{id}/history` | История статусов |
| GET | `/api/subscriptions/users/{userId}/active` | Активные подписки пользователя |
| GET | `/api/subscriptions/statistics` | Статистика по статусам |
| GET | `/api/subscriptions/export/csv` | Экспорт всех подписок в CSV |

## Пример запроса

### Создание подписки

```bash
curl -X POST http://localhost:8080/api/subscriptions \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "serviceName": "Netflix",
    "price": 15.99,
    "startDate": "2025-01-01",
    "endDate": "2025-12-31"
  }'
```

### Приостановка

```bash
curl -X POST http://localhost:8080/api/subscriptions/{id}/pause
```

### Продление

```bash
curl -X POST http://localhost:8080/api/subscriptions/{id}/renew \
  -H "Content-Type: application/json" \
  -d '{
    "newEndDate": "2026-12-31",
    "newPrice": 19.99
  }'
```

## Фильтрация и пагинация

```
GET /api/subscriptions?userId=1&status=ACTIVE&page=0&size=10&sortBy=createdAt&sortDirection=desc
```

Доступные фильтры: `userId`, `serviceName`, `status`, `startDateFrom`, `startDateTo`, `endDateFrom`, `endDateTo`

## Запуск тестов

```bash
# Все тесты (нужен Docker для интеграционных)
./gradlew test

# Только unit-тесты
./gradlew test --tests "com.subscription.service.*" --tests "com.subscription.controller.*"

# Только интеграционные
./gradlew test --tests "com.subscription.integration.*"
```

## Структура проекта

```
src/main/kotlin/com/subscription/
├── config/              # OpenAPI конфигурация
├── controller/          # REST контроллеры
├── dto/                 # Request/Response объекты
├── exception/           # Глобальная обработка ошибок
├── mapper/              # Маппинг Entity <-> DTO
├── model/               # JPA сущности и enum
├── repository/          # Spring Data JPA репозитории
├── scheduler/           # Автоматическое истечение подписок
└── service/             # Бизнес-логика
```

## Дополнительные возможности

- **Scheduler** — автоматический перевод подписок в EXPIRED (01:00 ежедневно)
- **Напоминания** — создание уведомлений для подписок, истекающих в ближайшие 3 дня (09:00 ежедневно)
- **Статистика** — количество подписок по каждому статусу
- **Экспорт CSV** — выгрузка всех подписок в файл

Расписание настраивается в `application.yml`:

```yaml
app:
  scheduler:
    expire-cron: "0 0 1 * * *"
    notify-cron: "0 0 9 * * *"
```
