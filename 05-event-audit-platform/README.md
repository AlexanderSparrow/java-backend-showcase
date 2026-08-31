# 📡 Event Audit Platform (event-audit-platform)

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-JSONB%20%26%20Partitioning-blue.svg)](https://www.postgresql.org/)
[![Async Processing](https://img.shields.io/badge/Async-Event%20Driven-purple.svg)](https://spring.io/)

Централизованная событийно-ориентированная платформа сквозного аудита и фиксации изменений (Audit Logging & Compliance) для распределенных бэкенд-сервисов.

---

## 🏗 Архитектура конвейера сбора и анализа событий

```mermaid
flowchart TD
    subgraph ClientServices ["Сервисы-источники"]
        AuthSvc["Auth Service"] -->|POST /api/v1/audit/events| Gateway["Audit Ingestion API"]
        OrderSvc["Order Service"] -->|POST /api/v1/audit/events| Gateway
        PaymentSvc["Payment Service"] -->|POST /api/v1/audit/events| Gateway
    end

    subgraph AuditPlatform ["Event Audit Platform"]
        Gateway --> AsyncIngest["Async Event Processor (@Async / Virtual Threads)"]
        AsyncIngest --> Validator["Schema & Correlation Validator"]
        Validator --> BatchWriter["Partitioned Batch Persister"]
        BatchWriter --> PG[("PostgreSQL Audit Store<br/>(JSONB, GIN Indexes, Partitioning)")]
    end

    subgraph Analytics ["Потребители и Отчёты"]
        SecurityAdmin["Security & Compliance Dashboard"] -->|GET /api/v1/audit/search| QueryAPI["Audit Query Engine (Specification / GIN)"]
        QueryAPI --> PG
    end
```

---

## ⚡ Ключевые инженерные решения

### 1. Гибкое хранение полезной нагрузки (JSONB + GIN-индексы)
Тело событий (`payload`, `diff_before`, `diff_after`) хранится в формате `JSONB` с поддержкой GIN-индексации, что позволяет выполнять быстрый поиск по любым произвольным полям без миграций схемы:

```sql
-- GIN-индекс для поиска по внутренним полям JSONB
CREATE INDEX idx_audit_events_payload_gin ON audit_events USING gin (payload jsonb_path_ops);

-- Составной B-Tree индекс для темпоральной выборки по акторам
CREATE INDEX idx_audit_events_actor_timestamp ON audit_events (actor_id, event_timestamp DESC);
```

### 2. Асинхронная неблокирующая обработка событий
Сбор событий не замедляет транзакции бизнес-сервисов благодаря асинхронному пулу потоков:

```java
@Async("auditTaskExecutor")
public CompletableFuture<Void> ingestEventAsync(AuditEventCreateDto eventDto) {
    AuditEvent enrichedEvent = auditEnricher.enrichWithMetadata(eventDto);
    auditRepository.save(enrichedEvent);
    return CompletableFuture.completedFuture(null);
}
```

### 3. Сквозная трассировка (Correlation ID / Trace ID)
Каждое событие аудита связывается с единым сквозным идентификатором `correlation_id` для отслеживания полной цепочки вызовов между микросервисами.
