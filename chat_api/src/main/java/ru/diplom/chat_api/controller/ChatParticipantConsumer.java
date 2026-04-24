package ru.diplom.chat_api.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import ru.diplom.chat_api.dto.AddParticipantRequest;
import ru.diplom.chat_api.model.enums.ParticipantRole;
import ru.diplom.chat_api.service.ChatService;

@Component
@RequiredArgsConstructor
@Slf4j
public class ChatParticipantConsumer {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "chat.add.participant.queue", durable = "true"),
            exchange = @Exchange(value = "trip.exchange", type = "topic"),
            key = "chat.add.participant.routing.key"
    ))
    public void addParticipant(String message) {
        try {
            log.info("Получено сырое сообщение: {}", message);
            
            String chatId = extractJsonValue(message, "chatId");
            String travelerEmail = extractJsonValue(message, "travelerEmail");
            String tripName = extractJsonValue(message, "tripName");
            
            AddParticipantRequest request = new AddParticipantRequest();
            request.setChatId(chatId);
            request.setTravelerEmail(travelerEmail);
            request.setTripName(tripName);
            
            log.info("Получен запрос на добавление участника {} в чат {}", 
                     request.getTravelerEmail(), request.getChatId());
            
            boolean isAdded = chatService.addParticipant(
                request.getChatId(), 
                request.getTravelerEmail(), 
                ParticipantRole.TOURIST
            );
            
            if (isAdded) {
                messagingTemplate.convertAndSend(
                    "/topic/chat/" + request.getChatId() + "/system",
                    "Пользователь " + request.getTravelerEmail() + " присоединился к чату"
                );
                log.info("Участник {} успешно добавлен в чат {}", 
                         request.getTravelerEmail(), request.getChatId());
            } else {
                log.warn("Не удалось добавить участника {} в чат {}", 
                         request.getTravelerEmail(), request.getChatId());
            }
        } catch (Exception e) {
            log.error("Ошибка при добавлении участника в чат: {}", e.getMessage(), e);
        }
    }
    
    private String extractJsonValue(String json, String key) {
        String searchPattern = "\"" + key + "\"\\s*:\\s*\"";
        int startIndex = -1;
        
        for (int i = 0; i < json.length() - key.length() - 4; i++) {
            if (json.charAt(i) == '"') {
                int endOfKey = json.indexOf('"', i + 1);
                if (endOfKey > i && json.substring(i + 1, endOfKey).equals(key)) {
                    int colonIndex = json.indexOf(':', endOfKey);
                    if (colonIndex > 0) {
                        int valueStart = json.indexOf('"', colonIndex + 1);
                        if (valueStart > 0) {
                            int valueEnd = json.indexOf('"', valueStart + 1);
                            if (valueEnd > valueStart) {
                                return json.substring(valueStart + 1, valueEnd);
                            }
                        }
                    }
                }
                i = endOfKey;
            }
        }
        
        log.warn("Не найдено значение для ключа: {}", key);
        return null;
    }
}