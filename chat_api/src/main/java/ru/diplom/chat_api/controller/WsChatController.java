package ru.diplom.chat_api.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import ru.diplom.chat_api.dto.ChatMessage;
import ru.diplom.chat_api.dto.MessageSend;
import ru.diplom.chat_api.service.ChatParticipantService;
import ru.diplom.chat_api.service.ChatService;
import ru.diplom.chat_api.service.MessageReadStatusService;
import ru.diplom.chat_api.service.MessageService;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class WsChatController {

    private final MessageService messageService;
    private final ChatService chatService;
    private final ChatParticipantService participantService;
    private final MessageReadStatusService statusService;

    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat/{chatId}/send")
    public void sendMessage(
            @DestinationVariable String chatId,
            @Payload ChatMessage chatMessage,
            Principal principal
    ){
        String userEmail = principal.getName();
        if(!participantService.canUserAccessChat(chatService.getChat(chatId), userEmail))
            return;

        MessageSend sentMessage = messageService.saveMessage(chatId, userEmail, chatMessage);

        messagingTemplate.convertAndSend(
                "/topic/chat/" + chatId,
                sentMessage
        );
    }

    @MessageMapping("/chat/{chatId}/typing")
    public void typing(
            @DestinationVariable String chatId,
            Principal principal
    ){
        messagingTemplate.convertAndSend(
                "/topic/chat/" + chatId + "/typing",
                principal.getName() + " печатает..."
        );
    }

    @MessageMapping("/chat/{messageId}/read")
    public void readMessage(@DestinationVariable Long messageId, Principal principal){
        statusService.changeReadStatus(messageId, principal.getName(), true);
    }
}
