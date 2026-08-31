# 💬 Avito Reply & Chat Automation Service (avito-reply)

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Avito API](https://img.shields.io/badge/Avito-Messenger%20API-blue.svg)](https://api.avito.ru/)
[![OAuth 2.0](https://img.shields.io/badge/OAuth-2.0%20Client-green.svg)](https://oauth.net/2/)
[![Redis](https://img.shields.io/badge/Redis-Token%20Cache-red.svg)](https://redis.io/)

Интеллектуальный бэкенд-сервис автоответов и лидогенерации для чатов платформы **Авито** через официальный Avito Messenger API / Webhooks.

---

## 🔄 Архитектура обработки входящих сообщений с Авито

```mermaid
sequenceDiagram
    autonumber
    actor Buyer as Покупатель (Авито)
    participant Avito as Сервер Авито (Webhook)
    participant WebhookCtrl as AvitoWebhookController
    participant Auth as Avito OAuth2 Token Manager (Redis)
    participant Engine as Auto-Reply Engine
    participant DB as PostgreSQL (Chats & Lead History)

    Buyer->>Avito: Сообщение: "Здравствуйте, товар ещё в наличии?"
    Avito->>WebhookCtrl: POST /api/v1/avito/webhook (Event: message.created)
    WebhookCtrl->>WebhookCtrl: Проверка подписи вебхука
    WebhookCtrl->>Auth: Получение действующего Bearer токена аккаунта
    WebhookCtrl->>Engine: Обработка намерения (Intent: AVAILABILITY_CHECK)
    Engine->>Engine: Подбор актуального шаблона с учетом статуса объявления
    Engine->>Avito: POST /messenger/v1/accounts/{user_id}/chats/{chat_id}/messages
    Avito-->>Buyer: Авто-ответ: "Здравствуйте! Да, товар в наличии, возможна доставка..."
    Engine->>DB: Сохранение диалога, лида и статуса автоответа
```

---

## ⚡ Ключевые инженерные решения

### 1. Автоматический OAuth2 Token Lifecycle в Redis
Работа с API Авито требует регулярного обновления токенов доступа (`client_credentials` / `authorization_code`). Токены кэшируются в Redis с TTL, а при истечении обновляются автоматически через потокобезопасный `ReactiveOAuth2AuthorizedClientManager` / `WebClient`.

### 2. Защита от спама и цикличных автоответов (Loop Prevention)
- Игнорирование собственных сообщений и системных уведомлений сервиса.
- Rate limiting: не более 1 автоответа в один диалог за заданный временной интервал.

### 3. Маршрутизация лидов
Интеграция с базой данных для фиксации контактов покупателей и передачи в CRM-систему.
