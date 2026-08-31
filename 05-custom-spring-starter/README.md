# ⚙️ Custom Spring Boot Starter (audit-logging-spring-boot-starter)

[![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![AOP](https://img.shields.io/badge/AspectJ-AOP-purple.svg)](https://www.eclipse.org/aspectj/)

Полностью рабочий эталонный пример **кастомного Spring Boot 3 стартера**, демонстрирующий глубокое понимание устройства Spring Boot Auto-Configuration, условий активации бинов и разработки модульных библиотек.

---

## ❓ Зачем нужны свои стартеры?

1. **Инкапсуляция сквозной функциональности (Cross-cutting Concerns):**
   - Единый аудит бизнес-операций, замер времени выполнения методов, централизованное логирование или интеграция с корпоративными сервисами (Keycloak, Auth, Metrics).
2. **Принцип «Convention over Configuration»:**
   - Подключающий сервис просто добавляет зависимость `dependency` в свой `pom.xml`, и вся магия работает «из коробки» с разумными значениями по умолчанию.
3. **Гибкое переопределение:**
   - Через `application.yml` или создание собственных бинов (`@ConditionalOnMissingBean`) потребитель стартера может кастомизировать поведение без изменения кода самого стартера.

---

## 🛠 Ключевые компоненты стартера

### 1. `AutoConfiguration.imports` (Стандарт Spring Boot 3.x)
В файле `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` регистрируется класс конфигурации:

```text
ru.sparrow.starter.audit.autoconfigure.AuditLoggingAutoConfiguration
```

### 2. Класс автоконфигурации с условиями
```java
@AutoConfiguration
@ConditionalOnProperty(prefix = "app.audit", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(AuditLoggingProperties.class)
public class AuditLoggingAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AuditLoggingAspect auditLoggingAspect(AuditLoggingProperties properties) {
        return new AuditLoggingAspect(properties);
    }
}
```

### 3. Использование в клиентском коде
Достаточно повесить аннотацию `@AuditLog` на любой контроллер или сервис:

```java
@AuditLog(action = "CREATE_TRANSFER", description = "Перевод средств между пользователями")
public TransferResult processTransfer(TransferRequest request) {
    ...
}
```
Логгер автоматически запишет входные параметры, время выполнения в миллисекундах и результат (или возникшее исключение).
