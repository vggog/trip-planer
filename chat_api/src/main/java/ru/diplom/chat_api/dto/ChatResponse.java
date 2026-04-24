package ru.diplom.chat_api.dto;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
@Schema(description = "Полная информация о чате")
public class ChatResponse {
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

    @Schema(
            description = "Дата и время сздания чата",
            example = "2024-01-15T10:30:00",
            requiredMode = Schema.RequiredMode.REQUIRED,
            pattern = "yyyy-MM-dd HH:mm:ss"
    )
    private LocalDateTime createdAt;

    @ArraySchema(
            schema = @Schema(
                    implementation = MessageResponse.class,
                    description = "Сообщение в чате"
            ),
            arraySchema = @Schema(
                    description = "Список свсех сообщений в чате (отсортированных по дате)",
                    requiredMode = Schema.RequiredMode.REQUIRED
            )
    )
    private List<MessageResponse> messages;
}
