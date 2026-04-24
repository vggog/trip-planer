package ru.diplom.chat_api.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diplom.chat_api.model.MessageReadStatus;
import ru.diplom.chat_api.repository.MessageReadStatusRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MessageReadStatusService {

    private final MessageReadStatusRepository statusRepository;

    @Transactional(readOnly = true)
    public MessageReadStatus getByMessageIdAndEmail(Long messageId, String email) {
        return statusRepository.findByMessageAndEmail(messageId, email)
                .orElseGet(() -> {
                    MessageReadStatus dummy = new MessageReadStatus();
                    dummy.setRead(false);
                    return dummy;
                });
    }

    @Transactional
    public void changeReadStatus(Long messageId, String userEmail, boolean status) {
        MessageReadStatus messageReadStatus = statusRepository.findByMessageAndEmail(messageId, userEmail)
                .orElseThrow(() -> new RuntimeException("Message status not found for update"));
        messageReadStatus.setRead(status);
        statusRepository.save(messageReadStatus);
    }
}