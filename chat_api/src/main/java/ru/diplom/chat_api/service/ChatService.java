package ru.diplom.chat_api.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diplom.chat_api.dto.ChatResponse;
import ru.diplom.chat_api.dto.ChatShortInfo;
import ru.diplom.chat_api.dto.CreateChatRequest;
import ru.diplom.chat_api.dto.MessageResponse;
import ru.diplom.chat_api.exception.BadRequestException;
import ru.diplom.chat_api.model.Chat;
import ru.diplom.chat_api.model.Message;
import ru.diplom.chat_api.model.MessageReadStatus;
import ru.diplom.chat_api.model.enums.ParticipantRole;
import ru.diplom.chat_api.repository.ChatRepository;
import ru.diplom.chat_api.repository.MessageRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRepository chatRepository;
    private final ChatParticipantService participantService;
    private final MessageRepository messageRepository;
    private final MessageReadStatusService statusService;

    @Transactional
    public Chat createChat(CreateChatRequest request, String guideEmail){
        boolean isExistChat = chatRepository.existsById(request.getId());
        if(isExistChat)
            throw new BadRequestException("Chat already exist");
        Chat chat = new Chat();
        chat.setId(request.getId());
        chat.setTripName(request.getTripName());
        chat.setGuideEmail(guideEmail);
        chat.setCreatedAt(LocalDateTime.now());


        Chat savedChat = chatRepository.save(chat);

        addParticipant(savedChat.getId(), guideEmail, ParticipantRole.GUIDE);

        return savedChat;
    }

    @Transactional
    public void deleteChat(String chatId){
        Chat chat = getChat(chatId);
        chatRepository.delete(chat);
    }

    @Transactional
    public boolean addParticipant(String chatId, String userEmail, ParticipantRole role){
        Chat chat = getChat(chatId);

        boolean alreadyParticipant = participantService.canUserAccessChat(chat, userEmail);

        if(!alreadyParticipant){
            participantService.saveParticipant(chat, userEmail, role);
            return true;
        }
        return false;
    }

    @Transactional
    public void removeParticipant(String chatId, String userEmail){
        participantService.deleteByChatIdAndEmail(chatId, userEmail);
    }

    @Transactional(readOnly = true)
    public Chat getChat(String chatId){
        return chatRepository.findById(chatId)
                .orElseThrow(() -> new BadRequestException("Chat not found"));
    }

    @Transactional(readOnly = true)
    public ChatShortInfo getShortInfo(String chatId, String email){
        Chat chat = getChat(chatId);
        ChatShortInfo shortInfo = new ChatShortInfo();

        shortInfo.setId(chat.getId());
        shortInfo.setGuideEmail(chat.getGuideEmail());
        shortInfo.setTripName(chat.getTripName());
        shortInfo.setCreatedAt(chat.getCreatedAt());
        shortInfo.setParticipantCount(participantService.countByChatId(chatId));
        shortInfo.setUnreadCount(messageRepository.unreadMessagesCount(chatId, email));

        return shortInfo;
    }

    @Transactional(readOnly = true)
    public ChatResponse getFullChat(String chatId, String userEmail){
        Chat chat = getChat(chatId);
        ChatResponse response = new ChatResponse();

        response.setId(chatId);
        response.setTripName(chat.getTripName());
        response.setCreatedAt(chat.getCreatedAt());
        response.setMessages(getMessageResponse(chatId, userEmail));

        return response;
    }

    private List<MessageResponse> getMessageResponse(String chatId, String email){
        List<Message> messages = messageRepository.findAllByChatId(chatId);
        AtomicLong count = new AtomicLong(0);
        return messages.stream()
                .map(ms -> {
                    MessageResponse response = new MessageResponse();
                    MessageReadStatus status = statusService.getByMessageIdAndEmail(ms.getId(), email);
                    response.setMessageId(ms.getId());
                    response.setSender(ms.getSenderEmail());
                    response.setContent(ms.getContent());
                    response.setTimestamp(ms.getTimestamp());
                    response.setRead(status.isRead());
                    response.setSerialNumber(count.incrementAndGet());

                    return response;
                }).toList();
    }

    @Transactional(readOnly = true)
    public List<ChatShortInfo> getAllChatsOfParticipant(String email){
        List<Chat> chats = chatRepository.findAllByParticipant(email);
        if(chats.isEmpty())
            return List.of();

        return chats.stream()
                .map(chat -> getShortInfo(chat.getId(), email))
                .toList();
    }
}
