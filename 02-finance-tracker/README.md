# 💰 Finance Tracker Backend Service (FinanceTracker)

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-6.x-green.svg)](https://spring.io/projects/spring-security)
[![Redis](https://img.shields.io/badge/Redis-Cache-red.svg)](https://redis.io/)
[![JWT](https://img.shields.io/badge/JWT-OAuth2-black.svg)](https://jwt.io/)

Бэкенд-сервис для ведения счетов, категорий расходов/доходов, бюджетирования, расчетной аналитики и генерации отчетов с многоуровневой защитой данных.

---

## 🔐 Архитектура аутентификации & Spring Security

```mermaid
sequenceDiagram
    autonumber
    actor Client as Клиент (SPA / Mobile)
    participant Sec as Spring Security Filter Chain
    participant JwtFilter as JwtAuthenticationFilter
    participant AuthMgr as AuthenticationManager
    participant DB as PostgreSQL
    participant Redis as Redis Cache

    Client->>Sec: POST /api/v1/auth/login (email, password)
    Sec->>AuthMgr: authenticate(UsernamePasswordAuthenticationToken)
    AuthMgr->>DB: Загрузка UserDetails & проверка BCrypt хэша
    AuthMgr-->>Client: 200 OK + JWT Access/Refresh Token

    Client->>Sec: GET /api/v1/accounts/analytics (Header: Bearer Token)
    Sec->>JwtFilter: Валидация подписи & срока жизни токена
    JwtFilter->>Sec: Установка SecurityContextHolder (Principal, Roles)
    Sec->>Redis: Проверка кэша аналитики (@Cacheable)
    alt Данные есть в кэше
        Redis-->>Client: Возврат кэшированного отчёта (TTL 10m)
    else Кэш пуст
        Sec->>DB: Расчёт агрегатов и сохранение в Redis
        DB-->>Client: Свежий отчёт
    end
```

---

## ⚡ Кэширование аналитики в Redis

В сервисе настроена стратегия кэширования для «тяжёлых» аналитических запросов с автоматической инвалидацией при создании новых транзакций:

```java
@Service
public class AnalyticsService {

    @Cacheable(value = "monthly_analytics", key = "#userId + '_' + #yearMonth")
    public MonthlyReportDto calculateMonthlyReport(Long userId, YearMonth yearMonth) {
        // Дорогостоящие агрегационные SQL-запросы с group by
        return reportRepository.aggregateReport(userId, yearMonth);
    }

    @CacheEvict(value = "monthly_analytics", key = "#userId + '_' + #transaction.yearMonth")
    public void recordTransaction(Long userId, TransactionDto transaction) {
        transactionRepository.save(...);
    }
}
```

---

## ⏱ Фоновые задачи (Spring Scheduler)
- Автоматический расчет плановых регулярных списаний (подписки, кредитные платежи).
- Формирование еженедельных уведомлений о превышении лимитов категорий бюджета.
