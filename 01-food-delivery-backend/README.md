# 🍕 Food Delivery Backend Platform (app-food-backend)

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)](https://www.postgresql.org/)
[![Liquibase](https://img.shields.io/badge/Liquibase-Migrations-red.svg)](https://www.liquibase.org/)

RESTful API платформа для сервиса доставки еды: управление ресторанами, меню, динамической корзиной, оформлением заказов и статусами оплаты.

---

## 🏗 Архитектурные решения & ACID-транзакции

### 1. Жизненный цикл заказа (State Machine)

```mermaid
stateDiagram-v2
    [*] --> CREATED: Клиент формирует заказ
    CREATED --> PENDING_PAYMENT: Резервирование остатков на складе
    PENDING_PAYMENT --> PAID: Успешная оплата (Webhook / Callback)
    PENDING_PAYMENT --> CANCELLED: Ошибка оплаты / Таймаут
    CANCELLED --> [*]: Возврат остатков
    PAID --> COOKING: Передан на кухню
    COOKING --> ON_DELIVERY: Передан курьеру
    ON_DELIVERY --> DELIVERED: Заказ доставлен
    DELIVERED --> [*]
```

---

## 🗄 Реляционная схема и оптимизация индексов

### ER-диаграмма данных

```mermaid
erDiagram
    USERS ||--o{ ORDERS : places
    RESTAURANTS ||--o{ DISHES : offers
    ORDERS ||--|{ ORDER_ITEMS : contains
    DISHES ||--o{ ORDER_ITEMS : ordered_in
    DISHES ||--|| PRODUCT_STOCKS : tracks_inventory

    USERS {
        bigint id PK
        varchar email UK
        varchar phone UK
        varchar full_name
        timestamp created_at
    }

    ORDERS {
        bigint id PK
        bigint user_id FK
        varchar status
        numeric total_amount
        timestamp created_at
    }

    DISHES {
        bigint id PK
        bigint restaurant_id FK
        varchar name
        numeric price
        boolean is_active
    }

    PRODUCT_STOCKS {
        bigint id PK
        bigint dish_id FK "UK"
        integer available_quantity
        bigint version "Optimistic Lock"
    }
```

### 💡 Стратегия индексирования:
1. **Составной B-Tree индекс `idx_orders_user_status_created` (`user_id`, `status`, `created_at DESC`):** оптимизирует выборку истории активных заказов пользователя и исключает `filesort`.
2. **Индекс на внешние ключи:** предотвращает `Table Scan` при каскадных проверках целостности.
3. **Уникальный индекс `idx_unique_user_phone`:** гарантирует бизнес-правило уникальности телефонных номеров.

---

## 🛡 Защита от Race Conditions при списании остатков
Для предотвращения двойного списания (Overbooking) используется пессимистическая блокировка уровня строки:

```java
public interface ProductStockRepository extends JpaRepository<ProductStock, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ProductStock s WHERE s.dish.id = :dishId")
    Optional<ProductStock> findByDishIdWithLock(@Param("dishId") Long dishId);
}
```

---

## 🚀 Запуск окружения

```bash
docker-compose up -d
```
