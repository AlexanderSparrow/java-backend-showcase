# 🚀 Java Backend & Enterprise Engineering Showcase

[![Java](https://img.shields.io/badge/Java-21-orange.svg?style=flat&logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen.svg?style=flat&logo=springboot)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg?style=flat&logo=postgresql)](https://www.postgresql.org/)
[![Redis](https://img.shields.io/badge/Redis-7-red.svg?style=flat&logo=redis)](https://redis.io/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg?style=flat&logo=docker)](https://www.docker.com/)
[![CI/CD](https://img.shields.io/badge/GitHub%20Actions-CI%2FCD-black.svg?style=flat&logo=githubactions)](https://github.com/features/actions)

Добро пожаловать в инженерное портфолио и витрину архитектурных решений. Здесь представлены ключевые модули, архитектура и практические примеры кода из моих проектов, демонстрирующие подход к проектированию надёжных, масштабируемых и отказоустойчивых сервисов на платформе **Java 21 / Spring Boot 3**, а также прикладных систем уровня Enterprise.

---

## 🧭 Навигация по проектам

| # | Проект | Ключевой стек | Основные архитектурные решения | Ссылка |
| :- | :--- | :--- | :--- | :-: |
| **01** | **Food Delivery Backend** (`app-food-backend`) | Java 21, Spring Boot 3, PostgreSQL, Liquibase, Testcontainers | **ACID-транзакции**, пессимистические блокировки (`@Lock`), B-Tree индексы, стейт-машина заказов | [Открыть](./01-food-delivery-backend) |
| **02** | **Finance Tracker Service** (`FinanceTracker`) | Java 21, Spring Security, Redis, PostgreSQL, MapStruct | **OAuth2 / JWT аутентификация**, двухуровневое кэширование в Redis, расчет регулярных платежей | [Открыть](./02-finance-tracker) |
| **03** | **Group Chat Engine** (`max-groupchat-back`) | Java 21, Spring WebSockets (STOMP), PostgreSQL | **Real-time messaging**, cursor-based пагинация истории сообщений, обработка очередей | [Открыть](./03-group-chat-engine) |
| **04** | **Wildberries Review SaaS** (`java-reviewpilot`) | Java 21, Spring Boot 3, REST Client, Resilience4j | **Production-like MVP SaaS** для селлеров Wildberries: Rate Limiting, автоматизация ответов, Multi-tenancy | [Открыть](./04-java-review-pilot) |
| **05** | **Event Audit Platform** (`event-audit-platform`) | Java 21, Spring Boot 3, PostgreSQL (JSONB / GIN), Async | **Событийно-ориентированная платформа аудита**: асинхронный ingestion, GIN-индексы, сквозной Correlation ID | [Открыть](./05-event-audit-platform) |
| **06** | **Avito Reply & Messaging** (`avito-reply`) | Java 21, Avito Messenger API, OAuth2, Redis Cache | Автоматизация чатов и автоответов Авито, управление OAuth2 токенами в Redis, защита от спам-петель | [Открыть](./06-avito-reply) |
| **07** | **ShareIt v2 Platform** (`shareit-v2`) | Java 21, Spring Boot 3, Multi-module (Gateway + Server) | Разделение на **Edge Gateway** и **Core Server**, валидация на границе, стейт-машина бронирования | [Открыть](./07-shareit-v2) |
| **08** | **IPMS: Industrial Management** (`equipment-installation-app`) | Enterprise DDD, Execution Graph, Live Demo | **Система управления монтажом и пусконаладкой**: графы причин и следствий, Project Cockpit, [Live Demo](https://ipms.gorobets-dev.ru) | [Открыть](./08-ipms-industrial-management) |

---

## 📊 Матрица инженерных компетенций

```mermaid
mindmap
  root((Alexander Gorobets<br/>Java & Enterprise))
    (Java Core & Concurrency)
      Java 21 Virtual Threads & Features
      Collections Framework internals
      Thread-safety & Pessimistic Locks
      Stream API & Functional paradigms
    (Spring Ecosystem)
      Spring Boot 3 & Auto-configuration
      Spring Data JPA & Specifications
      Spring Security (JWT, OAuth2, Filter Chain)
      Spring WebSockets & WebClient
    (Databases & Transactions)
      PostgreSQL & Advanced SQL (JSONB, GIN)
      ACID properties & Isolation levels
      Index optimization (B-Tree, composite)
      Liquibase migrations
    (Domain & Enterprise Architecture)
      Domain-Driven Design (DDD)
      Execution Graphs & Append-only Audit
      Marketplace APIs (Wildberries, Avito)
      Docker & CI/CD Pipelines
```

---

## 🛠 Ключевые архитектурные паттерны и практики

### 1. Транзакционная надежность и защита от Race Conditions (ACID)
В сервисе доставки еды и финансовых переводах реализовано строгое разграничение уровней изоляции транзакций и использование блокировок для защиты от гонок данных:

```java
@Transactional(isolation = Isolation.READ_COMMITTED)
public OrderResponseDto processOrderPlacement(Long orderId, PaymentDetailsDto payment) {
    // Пессимистическая блокировка записи остатков на складе (SELECT ... FOR UPDATE)
    ProductStock stock = stockRepository.findByIdWithPessimisticLock(productId)
        .orElseThrow(() -> new EntityNotFoundException("Товар не найден"));
        
    stock.reserve(requestedQuantity);
    ...
}
```

### 2. Управление интеграциями и Rate Limiting внешних API
Для интеграций с маркетплейсами (Wildberries, Авито) внедрены механизмы Resilience4j (RateLimiter, Retry with Exponential Backoff) и централизованное кэширование OAuth2-токенов в Redis.

### 3. Интеграционное тестирование с Testcontainers
Все сервисы покрыты сквозными интеграционными тестами с запуском реальных образов PostgreSQL и Redis в изолированных Docker-контейнерах.

---

## 👤 Контакты

- **Автор:** Горобец Александр Владимирович
- **Локация:** Новочеркасск (ЮФО, Россия)
- **GitHub:** [@AlexanderSparrow](https://github.com/AlexanderSparrow)
- **Email:** number.one@inbox.ru
- **Телефон:** +7 (928) 125-75-44 / +7 (900) 133-33-51
- **Live Demo IPMS:** [ipms.gorobets-dev.ru](https://ipms.gorobets-dev.ru)
