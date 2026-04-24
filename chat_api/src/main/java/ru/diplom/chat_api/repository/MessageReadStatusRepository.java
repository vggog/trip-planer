package ru.diplom.chat_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.diplom.chat_api.model.MessageReadStatus;

import java.util.Optional;

@Repository
public interface MessageReadStatusRepository extends JpaRepository<MessageReadStatus, Long> {

    @Query("SELECT s FROM MessageReadStatus s WHERE s.message.id = :messageId AND s.participant.email = :email")
    Optional<MessageReadStatus> findByMessageAndEmail(@Param("messageId") Long messageId, @Param("email") String email);
}
