# 🤝 ShareIt v2: Distributed Item Sharing Platform (shareit-v2)

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Microservices](https://img.shields.io/badge/Architecture-Gateway%20%2B%20Server-blue.svg)](https://spring.io/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)](https://www.postgresql.org/)

Архитектурная эволюция платформы бронирования и шеринга вещей (`ShareIt v2`): разделение на **Edge Gateway** и **Core Server**, валидация на границе периметра, оптимизация транзакционных запросов и стейт-машина бронирований.

---

## 🏗 Архитектура ShareIt v2 (Gateway + Server)

```mermaid
flowchart LR
    Client["Клиент (Web/App)"] -->|REST /items, /bookings| Gateway["ShareIt Gateway (Validation & Routing)"]
    Gateway -->|Pre-validated HTTP Request| Server["ShareIt Server (Core Business Domain)"]
    Server --> PostgreSQL[("PostgreSQL Database (ACID, Liquibase)")]
    Server --> Testcontainers["Testcontainers (Integration Suite)"]
```

---

## ⚡ Ключевые архитектурные улучшения в версии v2

### 1. Вынос валидации и изоляция контура (Edge Gateway)
Все проверки входных параметров, форматов дат, пагинации и прав доступа выполняются в легковесном `Gateway`, не нагружая сервер доменной логики невалидными запросами:

```java
@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
@Validated
public class GatewayBookingController {

    private final BookingClient bookingClient;

    @PostMapping
    public ResponseEntity<Object> bookItem(
            @RequestHeader("X-Sharer-User-Id") @Positive long userId,
            @RequestBody @Valid BookingCreateDto requestDto) {
        
        // Валидация диапазонов времени на шлюзе
        if (!requestDto.getEnd().isAfter(requestDto.getStart())) {
            throw new IllegalArgumentException("Дата окончания бронирования должна быть позже даты начала");
        }
        return bookingClient.bookItem(userId, requestDto);
    }
}
```

### 2. Стейт-машина статусов бронирования
- `WAITING` $\rightarrow$ `APPROVED` (подтверждено владельцем) / `REJECTED` (отклонено).
- `CANCELED` (отменено арендатором до начала).
- Проверка пересечения временных интервалов бронирований на уровне JPA-запросов и транзакций.

### 3. Оптимизация запросов через Fetch-планы
Исключение проблемы $N+1$ при выборке вещей с их последними и будущими бронированиями через `@EntityGraph` и `JOIN FETCH`.
