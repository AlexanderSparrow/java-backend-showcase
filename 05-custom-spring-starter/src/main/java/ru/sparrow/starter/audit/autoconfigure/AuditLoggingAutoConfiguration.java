package ru.sparrow.starter.audit.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import ru.sparrow.starter.audit.aspect.AuditLoggingAspect;

/**
 * Класс автоконфигурации стартера аудита.
 * Поддерживает отключение через свойство 'app.audit.enabled=false'.
 */
@AutoConfiguration
@ConditionalOnClass(AuditLoggingAspect.class)
@ConditionalOnProperty(prefix = "app.audit", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(AuditLoggingProperties.class)
@EnableAspectJAutoProxy
public class AuditLoggingAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AuditLoggingAspect auditLoggingAspect(AuditLoggingProperties properties) {
        return new AuditLoggingAspect(properties);
    }
}
