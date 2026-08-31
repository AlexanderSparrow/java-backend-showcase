package ru.sparrow.starter.audit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import ru.sparrow.starter.audit.aspect.AuditLoggingAspect;
import ru.sparrow.starter.audit.autoconfigure.AuditLoggingAutoConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

class AuditLoggingAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(AuditLoggingAutoConfiguration.class));

    @Test
    @DisplayName("Стартер должен автоматически создавать бин AuditLoggingAspect по умолчанию")
    void shouldRegisterAspectByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(AuditLoggingAspect.class);
        });
    }

    @Test
    @DisplayName("Стартер НЕ должен создавать бин при app.audit.enabled=false")
    void shouldNotRegisterAspectWhenDisabled() {
        contextRunner
                .withPropertyValues("app.audit.enabled=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(AuditLoggingAspect.class);
                });
    }
}
