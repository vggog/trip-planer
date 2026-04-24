package ru.diplom.chat_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Schema(description = "Информация о сообщении")
public class MessageResponse {
    @Schema(
            description = "Порядковый номер сообщения, чтобы не нарушать сортироку",
            example = "1",
            requiredMode = Schema.RequiredMode.REQUIRED,
            minimum = "1",
            type = "integer",
            format = "int64"
    )
    private Long serialNumber;

    @Schema(
            description = "Уникальный идентификатор сообщения",
            example = "1",
            requiredMode = Schema.RequiredMode.REQUIRED,
            type = "integer",
            format = "int64"
    )
    private Long messageId;

    @Schema(
            description = "Email отправителя",
            example = "user@gmail.com",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String sender;

    @Schema(
            description = "Содержимое сообщения",
            example = "Всем привет!",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String content;

    @Schema(
            description = "Время отправки сообщения",
            example = "2024-01-15T10:30:00",
            requiredMode = Schema.RequiredMode.REQUIRED,
            format = "date-time"
    )
    private LocalDateTime timestamp;

    @Schema(
            description = "Флаг, определяющий прочитано ли данное сообщение",
            example = "true",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private boolean isRead;
}
