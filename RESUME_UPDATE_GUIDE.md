# 📄 Руководство по обновлению резюме и отклику в «ИТК»

---

## 1. Обновленный блок «Опыт работы / Проекты» для резюме (HH.ru / PDF)

```text
Project activities | Java-разработчик

Инженерное портфолио и витрина решений: github.com/AlexanderSparrow/java-backend-showcase

Ключевые проекты:

1. Food Delivery Backend (app-food-backend)
Платформа доставки еды: управление ресторанами, динамической корзиной, оформлением заказов и оплатой.
- Спроектировал реляционную схему в PostgreSQL с B-Tree индексами и строгим соблюдением требований ACID.
- Реализовал защиту от гонок данных и двойных списаний остатков с помощью пессимистических блокировок (@Lock).
- Настроил миграции схемы БД через Liquibase и контейнеризацию в Docker Compose.
Стек: Java 21, Spring Boot 3, Spring Data JPA, PostgreSQL, Liquibase, Testcontainers, JUnit 5, Docker.

2. Wildberries Review Automation SaaS (java-reviewpilot)
Production-like MVP SaaS-платформа для селлеров маркетплейса Wildberries по автоматизации работы с отзывами через Open API.
- Спроектировал интеграцию с Wildberries Seller API с соблюдением строгих Rate Limits через Resilience4j (Token Bucket, Retry with Exponential Backoff).
- Реализовал движок автоматической генерации ответов и двухфазную обработку (авто-ответы на 4-5★, модерация 1-3★).
- Спроектировал multi-tenant архитектуру для безопасного хранения зашифрованных API-ключей селлеров.
Стек: Java 21, Spring Boot 3, Spring WebClient, Resilience4j, PostgreSQL, Docker.

3. Event Audit Platform (event-audit-platform)
Событийно-ориентированная платформа сквозного аудита и фиксации изменений (Compliance Logging).
- Спроектировал асинхронный конвейер приема событий без блокировки основного бизнес-потока.
- Реализовал хранение полезной нагрузки в JSONB с GIN-индексацией для быстрого полнотекстового поиска.
- Внедрил сквозную трассировку через correlation_id для отслеживания цепочек операций.
Стек: Java 21, Spring Boot 3, PostgreSQL (JSONB, GIN), Spring Async, JPA Specifications.

4. Avito Reply & Chat Automation (avito-reply)
Бэкенд-сервис автоответов и лидогенерации для чатов платформы Авито через официальный Messenger API.
- Спроектировал обработку входящих Webhooks и интеграцию с Avito Open API.
- Реализовал управление жизненным циклом OAuth2 токенов в Redis и защиту от спам-петель.
Стек: Java 21, Spring Boot 3, Avito API, OAuth2, Redis, PostgreSQL, WebClient.

5. Finance Tracker (FinanceTracker)
Сервис управления личными финансами, аналитики и расчетного бюджетирования.
- Настроил Security Filter Chain с JWT/OAuth2 аутентификацией и разграничением ролей.
- Реализовал двухуровневое кэширование агрегированной аналитики в Redis (@Cacheable, TTL, инвалидация).
Стек: Java 21, Spring Boot 3, Spring Security, Redis, PostgreSQL, MapStruct, Hibernate.

6. ShareIt v2: Distributed Item Sharing Platform (shareit-v2)
Платформа бронирования и шеринга вещей с микросервисной архитектурой.
- Разделил систему на Edge Gateway (валидация на границе контура) и Core Server (доменная логика).
- Реализовал стейт-машину статусов бронирования с проверкой пересечения временных интервалов.
Стек: Java 21, Spring Boot 3, Multi-module (Gateway + Server), PostgreSQL, Testcontainers.
```

---

## 2. Обновленный блок «Навыки»

```text
Java 21, Spring Boot 3, Spring Data JPA, Spring Security (JWT / OAuth2), Spring Web, Spring WebFlux (WebClient), Spring WebSockets, PostgreSQL (ACID, индексы B-Tree/GIN, JSONB), Redis (кэширование, сессии токенов), Liquibase, Docker, Docker Compose, Testcontainers, JUnit 5, Mockito, Resilience4j (Rate Limiting, Retry), Git, CI/CD (GitHub Actions), REST API, MapStruct, Lombok, Maven.
```

---

## 3. Сопроводительное письмо под вакансию «ИТК»

> **Тема:** Отклик на вакансию Junior Java Developer — Александр Горобец
> 
> Здравствуйте!
> 
> Меня зовут Александр, я Java-разработчик из Новочеркасска. Меня очень заинтересовала вакансия компании «ИТК», так как мне близок стек вашей команды и привлекает возможность работать в динамичной IT-компании на Юге России.
> 
> **Мой практический опыт в боевых проектах:**
> - **Java 21 / Spring Boot 3:** проектирование REST API, многомодульных сервисов (Gateway + Server в `shareit-v2`), событийно-ориентированного аудита (`event-audit-platform`) и real-time чатов (`max-groupchat-back`).
> - **Базы данных & ACID:** проектирование реляционных схем PostgreSQL, оптимизация запросов через B-Tree и GIN-индексы (JSONB), управление транзакционной изоляцией и пессимистическими блокировками (`@Lock(PESSIMISTIC_WRITE)`), версионирование схемы Liquibase.
> - **SaaS & Интеграции:** разработка коммерческих сервисов автоматизации для **Wildberries** (`java-reviewpilot`) и **Авито** (`avito-reply`) с контролем Rate Limits (Resilience4j) и управлением OAuth2 токенами в Redis.
> - **Безопасность & Инфраструктура:** настройка Spring Security (JWT / OAuth2), кэширование в Redis, контейнеризация Docker Compose, интеграционное тестирование с Testcontainers, CI/CD в GitHub Actions.
> 
> Ознакомиться с архитектурными решениями, схемами и примерами кода можно в моем портфолио:  
> 🔗 **Инженерная витрина проектов:** https://github.com/AlexanderSparrow/java-backend-showcase
> 
> Мой управленческий опыт помогает мне системно подходить к срокам, понимать бизнес-контекст и продуктивно работать в команде.
> 
> Буду рад пообщаться на техническом интервью!
> 
> С уважением,  
> Александр Горобец  
> Тел.: +7 (928) 125-75-44 | Telegram | number.one@inbox.ru
