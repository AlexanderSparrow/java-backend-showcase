package ru.sparrow.avitoreply.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.sparrow.avitoreply.client.AvitoMessengerClient;
import ru.sparrow.avitoreply.dto.AvitoIncomingMessageDto;
import ru.sparrow.avitoreply.dto.AvitoSendMessageRequest;
import ru.sparrow.avitoreply.entity.AvitoChatSession;
import ru.sparrow.avitoreply.entity.ReplyStatus;
import ru.sparrow.avitoreply.repository.AvitoChatSessionRepository;

import java.time.Instant;

/**
 * Сервис обработки входящих сообщений чата Авито и отправки автоответов.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AvitoMessageProcessingService {

    private final AvitoMessengerClient avitoClient;
    private final IntentClassifierService intentClassifier;
    private final AvitoChatSessionRepository chatRepository;

    @Transactional
    public void processIncomingMessage(Long accountId, AvitoIncomingMessageDto messageDto) {
        String chatId = messageDto.getChatId();
        String text = messageDto.getContent().getText();

        // 1. Игнорируем исходящие сообщения от самого бота/продавца
        if (messageDto.isAuthorMe()) {
            return;
        }

        log.info("Получено сообщение из чата Авито id={}, accountId={}: '{}'", chatId, accountId, text);

        // 2. Получаем или создаем сессию чата
        AvitoChatSession session = chatRepository.findByAccountIdAndChatId(accountId, chatId)
                .orElseGet(() -> AvitoChatSession.builder()
                        .accountId(accountId)
                        .chatId(chatId)
                        .itemId(messageDto.getItemId())
                        .createdAt(Instant.now())
                        .build());

        // 3. Защита от спама: если автоответ уже отправлялся недавно
        if (session.isRecentAutoReplySent()) {
            log.debug("Автоответ для чата {} пропущен (слишком частые сообщения)", chatId);
            return;
        }

        // 4. Определение намерения покупателя (наличие, цена, доставка)
        String answer = intentClassifier.generateResponse(messageDto.getItemId(), text);

        if (answer != null && !answer.isBlank()) {
            avitoClient.sendMessage(accountId, chatId, new AvitoSendMessageRequest("text", answer));

            session.setLastAutoReplyAt(Instant.now());
            session.setStatus(ReplyStatus.AUTO_ANSWERED);
            chatRepository.save(session);

            log.info("Автоответ в чат Авито {} успешно отправлен", chatId);
        }
    }
}
