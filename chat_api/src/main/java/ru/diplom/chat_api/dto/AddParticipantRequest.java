package ru.diplom.chat_api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AddParticipantRequest {
    private String chatId;
    private String travelerEmail;
    private String tripName;
}