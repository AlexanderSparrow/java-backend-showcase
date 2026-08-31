# 🛍 Wildberries Review Automation SaaS (java-reviewpilot)

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Wildberries API](https://img.shields.io/badge/Wildberries-Seller%20API-purple.svg)](https://dev.wildberries.ru/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)](https://www.postgresql.org/)
[![Resilience4j](https://img.shields.io/badge/Resilience4j-Rate%20Limiting-green.svg)](https://resilience4j.readme.io/)

Production-like MVP SaaS-платформа для селлеров маркетплейса **Wildberries**: автоматизация обработки, анализа тональности и генерации персонализированных ответов на отзывы покупателей через Wildberries Seller Open API.

---

## 🏗 Архитектура SaaS-пайплайна обработки отзывов

```mermaid
sequenceDiagram
    autonumber
    participant Scheduler as Spring Scheduler / Poller
    participant WbClient as WB Open API Client (Rate-Limited)
    participant Engine as Review Processing & AI Engine
    participant DB as PostgreSQL (Multi-tenant)
    participant Seller as Личный кабинет селлера (REST API)

    Scheduler->>WbClient: Запрос нерассмотренных отзывов (GET /api/v1/feedbacks)
    WbClient-->>Scheduler: Список новых отзывов (текст, рейтинг 1-5★, артикулы)
    
    loop Для каждого отзыва
        Scheduler->>Engine: Анализ тональности, наличия брака и параметров товара
        Engine->>Engine: Подбор шаблона / AI-генерация вежливого ответа (Tone-of-Voice)
        Engine->>WbClient: Отправка ответа (PATCH /api/v1/feedbacks)
        Engine->>DB: Сохранение отзыва, сгенерированного ответа и статуса
    end

    Seller->>DB: Просмотр аналитики, конверсии и истории ответов
```

---

## ⚡ Ключевые инженерные решения

### 1. Управление Rate Limiting маркетплейса (Resilience4j / Token Bucket)
API Wildberries имеет строгие лимиты на частоту запросов (RPS/RPM). В сервисе реализован ограничитель частоты вызовов и политика повторных попыток с экспоненциальной задержкой (Exponential Backoff):

```java
@RateLimiter(name = "wildberriesApiRateLimiter", fallbackMethod = "handleRateLimitFallback")
@Retry(name = "wildberriesApiRetry")
public List<WbFeedbackDto> fetchUnansweredFeedbacks(String apiKey, int take, int skip) {
    return wbWebClient.get()
            .uri(uriBuilder -> uriBuilder.path("/api/v1/feedbacks")
                    .queryParam("isAnswered", false)
                    .queryParam("take", take)
                    .queryParam("skip", skip)
                    .build())
            .header("Authorization", apiKey)
            .retrieve()
            .bodyToFlux(WbFeedbackDto.class)
            .collectList()
            .block();
}
```

### 2. Multi-Tenancy & Безопасность ключей API селлеров
- Изоляция данных каждого магазина/селлера на уровне схемы БД (`tenant_id`).
- Хранение API-токенов поставщиков Wildberries в зашифрованном виде (AES-256 GCM).

### 3. Двухфазная обработка негативных отзывов
- Автоматический ответ на позитивные отзывы (4–5 звёзд) с благодарностью и рекомендацией сопутствующих артикулов.
- Отправка алертов и перевод отзывов с оценкой 1–3 звезды в статус `MANUAL_REVIEW` для предотвращения репутационных рисков.
