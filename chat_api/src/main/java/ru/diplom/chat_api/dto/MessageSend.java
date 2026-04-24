package ru.diplom.chat_api.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class MessageSend {

    private String sender;
    private String content;
    private LocalDateTime timestamp;
}
