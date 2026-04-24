package ru.diplom.chat_api.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.diplom.chat_api.dto.CreateChatRequest;
import ru.diplom.chat_api.service.ChatService;

@Component
@RequiredArgsConstructor
@Slf4j
public class TripChatConsumer {

    private final ChatService chatService;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "chat.create.queue", durable = "true"),
            exchange = @Exchange(value = "trip.exchange", type = "topic"),
            key = "chat.create.routing.key"
    ))
    public void receiveCreateChat(String message) {
        try {
            log.info("Получено сообщение: {}", message);
            
            String id = extractValue(message, "id");
            String tripName = extractValue(message, "tripName");
            String creatorEmail = extractValue(message, "creatorEmail");
            
            CreateChatRequest request = new CreateChatRequest();
            request.setId(id);
            request.setTripName(tripName);
            request.setCreatorEmail(creatorEmail);
            
            log.info("СООБЩЕНИЕ ПОЛУЧЕНО ИЗ ОЧЕРЕДИ: {}", request.getId());
            chatService.createChat(request, request.getCreatorEmail());
            log.info("Чат {} успешно создан асинхронно", request.getId());
        } catch (Exception e) {
            log.error("Ошибка при обработке сообщения: {}", e.getMessage(), e);
        }
    }
    
    private String extractValue(String json, String key) {
        String searchKey = "\"" + key + "\":\"";
        int start = json.indexOf(searchKey);
        if (start == -1) {
            searchKey = "\"" + key + "\":";
            start = json.indexOf(searchKey);
            if (start == -1) return null;
            start += searchKey.length();
            int end = json.indexOf(",", start);
            if (end == -1) end = json.indexOf("}", start);
            return json.substring(start, end).replace("\"", "");
        }
        start += searchKey.length();
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }
}