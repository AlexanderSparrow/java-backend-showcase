# 🚀 Java Backend Engineering Showcase

[![Java](https://img.shields.io/badge/Java-21-orange.svg?style=flat&logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen.svg?style=flat&logo=springboot)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg?style=flat&logo=postgresql)](https://www.postgresql.org/)
[![Redis](https://img.shields.io/badge/Redis-7-red.svg?style=flat&logo=redis)](https://redis.io/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg?style=flat&logo=docker)](https://www.docker.com/)
[![CI/CD](https://img.shields.io/badge/GitHub%20Actions-CI%2FCD-black.svg?style=flat&logo=githubactions)](https://github.com/features/actions)

Добро пожаловать в инженерное портфолио и витрину архитектурных решений. Здесь представлены ключевые модули, архитектура и практические примеры кода из моих бэкенд-проектов, демонстрирующие подход к проектированию надёжных, масштабируемых и отказоустойчивых сервисов на платформе **Java 21 / Spring Boot 3**.

---

## 🧭 Навигация по проектам

| # | Проект | Ключевой стек | Основные архитектурные решения | Ссылка |
| :- | :--- | :--- | :--- | :-: |
| **01** | **Food Delivery Backend** | Java 21, Spring Boot 3, PostgreSQL, Liquibase, Testcontainers | **ACID-транзакции**, пессимистические блокировки (`@Lock`), B-Tree индексы, стейт-машина заказов | [Открыть](./01-food-delivery-backend) |
| **02** | **Finance Tracker Service** | Java 21, Spring Security, Redis, PostgreSQL, MapStruct | **OAuth2 / JWT аутентификация**, двухуровневое кэширование в Redis, расчет регулярных платежей | [Открыть](./02-finance-tracker) |
| **03** | **Group Chat Engine** | Java 21, Spring WebSockets (STOMP), PostgreSQL | **Real-time messaging**, пагинация истории сообщений, обработка очередей | [Открыть](./03-group-chat-engine) |
| **04** | **Wildberries Review SaaS (ReviewPilot)** | Java 21, Spring Boot 3, REST Client, Resilience4j | **Production-like MVP SaaS** для селлеров Wildberries: Rate Limiting, автоматизация ответов на отзывы, Multi-tenancy | [Открыть](./04-java-review-pilot) |
| **05** | **Custom Spring Boot Starter** | Spring Boot 3 Auto-configuration, AOP, CGLIB | **Написание собственных Spring Boot стартеров**, `AutoConfiguration.imports`, кастомный аудит | [Открыть](./05-custom-spring-starter) |

---

## 📊 Матрица инженерных компетенций

```mermaid
mindmap
  root((Alexander Gorobets<br/>Java Backend))
    (Java Core & Concurrency)
      Java 21 Virtual Threads & Features
      Collections Framework internals
      Thread-safety & Pessimistic Locks
      Stream API & Functional paradigms
    (Spring Ecosystem)
      Spring Boot 3 & Auto-configuration
      Spring Data JPA & Specifications
      Spring Security (JWT, OAuth2, Filter Chain)
      Custom Starters & AOP
    (Databases & Transactions)
      PostgreSQL & Advanced SQL
      ACID properties & Isolation levels
      Index optimization (B-Tree, composite)
      Liquibase migrations
    (Architecture & Tools)
      Docker & Multi-container environments
      Redis Cache (TTL, eviction policies)
      CI/CD Pipelines (GitHub Actions)
      Integration tests (Testcontainers, JUnit 5)
```

---

## 🛠 Ключевые архитектурные паттерны и практики

### 1. Транзакционная надежность и защита от Race Conditions (ACID)
В сервисе доставки еды и финансовых переводах реализовано строгое разграничение уровней изоляции транзакций и использование блокировок для защиты от гонок данных (Double-spending / Stock overbooking):

```java
@Transactional(isolation = Isolation.READ_COMMITTED)
public OrderResponseDto processOrderPlacement(Long orderId, PaymentDetailsDto payment) {
    // Пессимистическая блокировка записи остатков на складе
    ProductStock stock = stockRepository.findByIdWithPessimisticLock(productId)
        .orElseThrow(() -> new EntityNotFoundException("Товар не найден"));
        
    stock.reserve(requestedQuantity); // проверка и списание
    ...
}
```

### 2. Spring Boot 3 Auto-Configuration & Кастомные стартеры
В репозитории представлен полноценный пример создания **собственного Spring Boot Starter** ([`05-custom-spring-starter`](./05-custom-spring-starter)) с поддержкой:
- Механизма автоконфигурации через `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`;
- Аннотаций условий `@ConditionalOnProperty` и `@ConditionalOnMissingBean`;
- Типобезопасных свойств через `@ConfigurationProperties`.

### 3. Интеграционное тестирование с Testcontainers
Все сервисы покрыты сквозными интеграционными тестами с запуском реальных образов PostgreSQL и Redis в Docker:

```java
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderControllerIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
}
```

---

## 👤 Контакты

- **Автор:** Горобец Александр Владимирович
- **Локация:** Новочеркасск (ЮФО, Россия)
- **GitHub:** [@AlexanderSparrow](https://github.com/AlexanderSparrow)
- **Email:** number.one@inbox.ru
- **Телефон:** +7 (928) 125-75-44 / +7 (900) 133-33-51
