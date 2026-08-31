package ru.sparrow.reviewpilot.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.sparrow.reviewpilot.client.WildberriesApiClient;
import ru.sparrow.reviewpilot.dto.WbFeedbackDto;
import ru.sparrow.reviewpilot.dto.WbSendAnswerRequest;
import ru.sparrow.reviewpilot.entity.FeedbackProcessingStatus;
import ru.sparrow.reviewpilot.entity.ProcessedFeedback;
import ru.sparrow.reviewpilot.repository.ProcessedFeedbackRepository;

import java.time.Instant;
import java.util.List;

/**
 * Сервис автоматической синхронизации и ответа на отзывы покупателей Wildberries.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WildberriesReviewAutomationService {

    private final WildberriesApiClient wbApiClient;
    private final ResponseGenerationEngine responseEngine;
    private final ProcessedFeedbackRepository feedbackRepository;

    @Transactional
    public void processPendingFeedbacksForSeller(Long tenantId, String encryptedApiKey) {
        log.info("Запуск обработки отзывов для tenantId={}", tenantId);

        List<WbFeedbackDto> unhandled = wbApiClient.fetchUnansweredFeedbacks(encryptedApiKey, 50, 0);

        for (WbFeedbackDto feedback : unhandled) {
            if (feedbackRepository.existsByWbFeedbackId(feedback.getId())) {
                continue;
            }

            // Обработка 5-звездочных отзывов в автоматическом режиме
            if (feedback.getProductValuation() >= 4) {
                String replyText = responseEngine.generatePositiveReply(
                        feedback.getSubjectName(),
                        feedback.getText(),
                        feedback.getProductValuation()
                );

                wbApiClient.sendAnswer(encryptedApiKey, new WbSendAnswerRequest(feedback.getId(), replyText));

                saveAuditRecord(tenantId, feedback, replyText, FeedbackProcessingStatus.AUTO_ANSWERED);
                log.info("Автоматически опубликован ответ на отзыв id={} ({}★)", feedback.getId(), feedback.getProductValuation());
            } else {
                // Негативные отзывы (1-3★) требуют ручной проверки или эскалации
                saveAuditRecord(tenantId, feedback, null, FeedbackProcessingStatus.REQUIRES_HUMAN_REVIEW);
                log.warn("Отзыв id={} с оценкой {}★ отправлен на модерацию", feedback.getId(), feedback.getProductValuation());
            }
        }
    }

    private void saveAuditRecord(Long tenantId, WbFeedbackDto dto, String reply, FeedbackProcessingStatus status) {
        ProcessedFeedback entity = ProcessedFeedback.builder()
                .tenantId(tenantId)
                .wbFeedbackId(dto.getId())
                .productValuation(dto.getProductValuation())
                .customerReview(dto.getText())
                .generatedAnswer(reply)
                .status(status)
                .processedAt(Instant.now())
                .build();
        feedbackRepository.save(entity);
    }
}
