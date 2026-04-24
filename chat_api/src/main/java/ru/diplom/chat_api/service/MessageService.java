package ru.diplom.chat_api.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diplom.chat_api.dto.ChatMessage;
import ru.diplom.chat_api.dto.MessageSend;
import ru.diplom.chat_api.model.Chat;
import ru.diplom.chat_api.model.ChatParticipant;
import ru.diplom.chat_api.model.Message;
import ru.diplom.chat_api.model.MessageReadStatus;
import ru.diplom.chat_api.repository.MessageRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final ChatService chatService;
    private final ChatParticipantService participantService;
    private final MessageRepository messageRepository;

    @Transactional
    public MessageSend saveMessage(String chatId, String userEmail, ChatMessage chatMessage) {
        Chat chat = chatService.getChat(chatId);

        Message message = new Message();
        message.setChat(chat);
        message.setSenderEmail(userEmail);
        message.setContent(chatMessage.getContent());
        message.setTimestamp(LocalDateTime.now());

        message = messageRepository.save(message);

        List<ChatParticipant> participants = participantService.getAllByChatId(chatId);

        for (ChatParticipant participant : participants){
            MessageReadStatus status = new MessageReadStatus();
             status.setMessage(message);
             status.setParticipant(participant);
             status.setRead(participant.getEmail().equals(userEmail));
             message.getStatuses().add(status);
             participant.getStatuses().add(status);
        }
        MessageSend send = new MessageSend();
        send.setContent(message.getContent());
        send.setTimestamp(message.getTimestamp());
        send.setSender(message.getSenderEmail());

        return send;
    }
}
