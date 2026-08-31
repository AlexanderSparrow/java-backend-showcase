# 📄 Руководство по обновлению резюме и отклику в «ИТК»

---

## 1. Как опубликовать Showcase на GitHub (3 простых шага)

1. Создайте новый **публичный** репозиторий на GitHub с именем:
   ```text
   java-backend-showcase
   ```
2. Откройте терминал в папке проекта (`java-backend-showcase`) и выполните:
   ```bash
   git init
   git add .
   git commit -m "feat: initial java backend engineering showcase"
   git branch -M main
   git remote add origin https://github.com/AlexanderSparrow/java-backend-showcase.git
   git push -u origin main
   ```
3. Закрепите (Pin) репозиторий в вашем профиле GitHub.

---

## 2. Текст для замены в резюме (Блок «Опыт работы / Проекты»)

```text
Project activities | Java-разработчик

Инженерная витрина решений и исходники: github.com/AlexanderSparrow/java-backend-showcase

Ключевые проекты:

1. Food Delivery Backend (app-food-backend)
Платформа доставки еды: управление ресторанами, динамической корзиной, оформлением заказов и оплатой.
- Спроектировал реляционную схему в PostgreSQL с индексами (составные B-Tree) и строгим соблюдением требований ACID.
- Реализовал защиту от гонок данных и двойных списаний остатков с помощью пессимистических блокировок (@Lock).
- Настроил миграции схемы БД через Liquibase и контейнеризацию в Docker Compose.
Стек: Java 21, Spring Boot 3, Spring Data JPA, PostgreSQL, Liquibase, Testcontainers, JUnit 5, Docker.

2. Finance Tracker (FinanceTracker)
Сервис управления личными финансами, аналитики и расчетного бюджетирования.
- Настроил Security Filter Chain с JWT/OAuth2 аутентификацией и разграничением ролей.
- Реализовал двухуровневое кэширование агрегированной аналитики в Redis (@Cacheable, TTL, инвалидация).
- Разработал фоновые задачи (Spring Scheduled) для периодических расчётов регулярных платежей.
Стек: Java 21, Spring Boot 3, Spring Security, Redis, PostgreSQL, MapStruct, Hibernate.

3. Custom Spring Boot Starter (audit-logging-spring-boot-starter)
Разработка переиспользуемого Spring Boot 3 стартера для сквозного аудита бизнес-операций.
- Реализовал автоконфигурацию бинов через AutoConfiguration.imports и аннотации условий (@ConditionalOnProperty).
- Спроектировал AOP-аспект (@AuditLog) для централизованного замера производительности и логирования.
Стек: Java 21, Spring Boot 3 Auto-configuration, Spring AOP, Maven.

4. Wildberries Review Automation SaaS (java-reviewpilot)
Production-like MVP SaaS-платформа для селлеров маркетплейса Wildberries по автоматизации работы с отзывами через Open API.
- Спроектировал интеграцию с Wildberries Seller API с соблюдением строгих Rate Limits через Resilience4j (Token Bucket, Retry with Exponential Backoff).
- Реализовал движок автоматической генерации персонализированных ответов на отзывы и двухфазную обработку (авто-ответы на 4-5★, модерация 1-3★).
- Спроектировал multi-tenant архитектуру для безопасного хранения зашифрованных API-ключей селлеров.
Стек: Java 21, Spring Boot 3, Spring WebClient, Resilience4j, PostgreSQL, Docker.
```

---

## 3. Обновление блока «Навыки» в резюме

```text
Java 21, Spring Boot 3, Spring Data JPA, Spring Security (JWT / OAuth2), Spring Web, Spring AOP, Custom Spring Boot Starters, PostgreSQL (ACID, оптимизация индексов), Redis, Liquibase, Docker, Docker Compose, Testcontainers, JUnit 5, Mockito, Git (GitFlow), CI/CD (GitHub Actions), REST API, MapStruct, Lombok, Maven.
```

---

## 4. Сопроводительное письмо под вакансию «ИТК»

> **Тема:** Отклик на вакансию Junior Java Developer (Александр Горобец)
> 
> Здравствуйте!
> 
> Меня зовут Александр, я Java-разработчик из Новочеркасска. Меня очень заинтересовала вакансия компании «ИТК», так как мне близок стек вашей команды и привлекает возможность работать в IT-компании с Юга России.
> 
> **Мой практический опыт и компетенции:**
> - **Java 21 / Spring Boot 3:** разработка REST API, проектирование бизнес-логики, глубокое понимание устройства Spring Boot Auto-configuration и опыт создания **кастомных стартеров** (написал свой `audit-logging-spring-boot-starter`).
> - **Базы данных & ACID:** проектирование реляционных схем PostgreSQL, оптимизация запросов через B-Tree индексы, управление транзакционной изоляцией и блокировками (`@Lock(PESSIMISTIC_WRITE)`), версионирование схемы Liquibase.
> - **Безопасность & Инфраструктура:** настройка Spring Security (JWT / OAuth2), кэширование в Redis, контейнеризация Docker Compose, интеграционное тестирование с Testcontainers.
> - **CI/CD & Git:** настройка пайплайнов GitHub Actions, командная работа по GitFlow.
> 
> Ознакомиться с архитектурными решениями, диаграммами и примерами кода можно в моем портфолио:
> 🔗 **Инженерная витрина проектов:** https://github.com/AlexanderSparrow/java-backend-showcase
> 
> Мой управленческий бэкграунд позволяет мне ответственно подходить к срокам, понимать бизнес-ценность задач и эффективно взаимодействовать с командой.
> 
> Буду рад пообщаться на техническом интервью!
> 
> С уважением,  
> Александр Горобец  
> Тел.: +7 (928) 125-75-44 | Telegram | number.one@inbox.ru
