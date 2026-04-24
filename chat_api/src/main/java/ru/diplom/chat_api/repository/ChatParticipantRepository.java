package ru.diplom.chat_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.diplom.chat_api.model.Chat;
import ru.diplom.chat_api.model.ChatParticipant;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatParticipantRepository extends JpaRepository<ChatParticipant, Long> {

    @Query("SELECT p FROM ChatParticipant p WHERE p.email = :email AND p.chat.id = :chatId")
    Optional<ChatParticipant> findByEmailAndChatId(@Param("email") String email, @Param("chatId") String chatId);

    boolean existsByChatAndEmail(Chat chat, String email);

    long countByChatId(String chatId);

    List<ChatParticipant> findAllByChatId(String chatId);

}
