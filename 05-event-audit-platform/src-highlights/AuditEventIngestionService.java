package ru.sparrow.eventaudit.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.sparrow.eventaudit.dto.AuditEventCreateDto;
import ru.sparrow.eventaudit.entity.AuditEvent;
import ru.sparrow.eventaudit.repository.AuditEventRepository;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Сервис асинхронной фиксации событий аудита.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditEventIngestionService {

    private final AuditEventRepository auditRepository;

    @Async("auditEventExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CompletableFuture<UUID> ingestEvent(AuditEventCreateDto dto) {
        log.debug("Фиксация события аудита: service={}, action={}, actorId={}",
                dto.getSourceService(), dto.getActionType(), dto.getActorId());

        AuditEvent event = AuditEvent.builder()
                .correlationId(dto.getCorrelationId() != null ? dto.getCorrelationId() : UUID.randomUUID().toString())
                .sourceService(dto.getSourceService())
                .actorId(dto.getActorId())
                .actorRole(dto.getActorRole())
                .actionType(dto.getActionType())
                .entityType(dto.getEntityType())
                .entityId(dto.getEntityId())
                .payloadJson(dto.getPayloadJson())
                .ipAddress(dto.getIpAddress())
                .eventTimestamp(Instant.now())
                .build();

        AuditEvent saved = auditRepository.save(event);
        log.info("Событие аудита id={} успешно сохранено", saved.getId());

        return CompletableFuture.completedFuture(saved.getId());
    }
}
