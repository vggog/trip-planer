package ru.diplom.chat_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Данные для создания чата")
public class CreateChatRequest {

    @Schema(
            description = "Уникальный идентификатор чата",
            example = "trip-1",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String id;

    @Schema(
            description = "Название чата, соответствует названию поездки",
            example = "Поездка в Лондон",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String tripName;

    private String creatorEmail;
}
