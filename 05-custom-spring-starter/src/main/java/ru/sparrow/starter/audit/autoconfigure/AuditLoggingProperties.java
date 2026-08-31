package ru.sparrow.starter.audit.autoconfigure;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Конфигурационные параметры стартера аудита.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "app.audit")
public class AuditLoggingProperties {

    /**
     * Включение/отключение функционала аудита.
     */
    private boolean enabled = true;

    /**
     * Префикс логов для фильтрации в ELK/Graylog.
     */
    private String logPrefix = "[AUDIT]";

    /**
     * Порог медленных операций в миллисекундах (для предупреждений в логах).
     */
    private long slowOperationThresholdMs = 1000;
}
