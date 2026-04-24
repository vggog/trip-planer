package ru.diplom.chat_api.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diplom.chat_api.exception.BadRequestException;
import ru.diplom.chat_api.model.Chat;
import ru.diplom.chat_api.model.ChatParticipant;
import ru.diplom.chat_api.model.enums.ParticipantRole;
import ru.diplom.chat_api.repository.ChatParticipantRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ChatParticipantService {

    private final ChatParticipantRepository participantRepository;

    @Transactional(readOnly = true)
    public boolean canUserAccessChat(Chat chat, String userEmail){
        return participantRepository.existsByChatAndEmail(chat, userEmail);
    }

    @Transactional(readOnly = true)
    public long countByChatId(String chatId){
        return participantRepository.countByChatId(chatId);
    }

    @Transactional(readOnly = true)
    public List<ChatParticipant> getAllByChatId(String chatId){
        return participantRepository.findAllByChatId(chatId);
    }

    @Transactional
    public void saveParticipant(Chat chat, String userEmail, ParticipantRole role){
        ChatParticipant participant = new ChatParticipant();
        participant.setChat(chat);
        participant.setEmail(userEmail);
        participant.setRole(role);
        participant.setJoinedAt(LocalDateTime.now());
        chat.getParticipants().add(participant);
        participantRepository.save(participant);
    }

    @Transactional
    public void deleteByChatIdAndEmail(String chatId, String email){
        Optional<ChatParticipant> optional = participantRepository.findByEmailAndChatId(email, chatId);
        if(optional.isEmpty())
            throw new BadRequestException(String.format("Participant with chatId: %s and email: %s no found", chatId, email));
        participantRepository.delete(optional.get());
    }
}
