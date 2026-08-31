package ru.sparrow.starter.audit.aspect;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import ru.sparrow.starter.audit.annotation.AuditLog;
import ru.sparrow.starter.audit.autoconfigure.AuditLoggingProperties;

import java.util.Arrays;

/**
 * AOP-аспект перехвата методов, помеченных аннотацией @AuditLog.
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class AuditLoggingAspect {

    private final AuditLoggingProperties properties;

    @Around("@annotation(auditLog)")
    public Object logAudit(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodName = signature.getDeclaringType().getSimpleName() + "." + signature.getName();
        String action = auditLog.action().isBlank() ? methodName : auditLog.action();

        long startTime = System.currentTimeMillis();

        if (auditLog.logParams() && log.isInfoEnabled()) {
            log.info("{} START Action: [{}] Method: {} Args: {}",
                    properties.getLogPrefix(), action, methodName, Arrays.toString(joinPoint.getArgs()));
        }

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;

            if (duration >= properties.getSlowOperationThresholdMs()) {
                log.warn("{} SLOW_OP Action: [{}] Method: {} ExecutionTime: {}ms",
                        properties.getLogPrefix(), action, methodName, duration);
            } else if (log.isInfoEnabled()) {
                log.info("{} SUCCESS Action: [{}] Method: {} ExecutionTime: {}ms",
                        properties.getLogPrefix(), action, methodName, duration);
            }

            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("{} FAILED Action: [{}] Method: {} ExecutionTime: {}ms Error: {}",
                    properties.getLogPrefix(), action, methodName, duration, ex.getMessage());
            throw ex;
        }
    }
}
