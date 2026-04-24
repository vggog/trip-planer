package ru.diplom.chat_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.diplom.chat_api.model.Message;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE m.chat.id = :chatId ORDER BY m.timestamp")
    List<Message> findAllByChatId(@Param("chatId") String chatId);

    @Query("SELECT COUNT(m) FROM Message m " +
            "JOIN m.statuses s WHERE m.chat.id = :chatId AND s.participant.email = :email AND s.isRead = false")
    long unreadMessagesCount(@Param("chatId") String chatId, @Param("email") String email);
}
