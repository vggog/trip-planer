package ru.diplom.chat_api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "message_read_status")
@Getter
@Setter
public class MessageReadStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "message_id", nullable = false)
    private Message message;

    @ManyToOne
    @JoinColumn(name = "participant_id", nullable = false)
    private ChatParticipant participant;

    @Column(nullable = false)
    private boolean isRead = false;
}
