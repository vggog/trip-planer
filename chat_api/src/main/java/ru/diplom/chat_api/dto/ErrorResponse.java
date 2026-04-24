package ru.diplom.chat_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Ответ с ошибкой")
public class ErrorResponse {

    @Schema(
            description = "HTTP статус",
            example = "200",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private int status;

    @Schema(
            description = "Сообщение об ошибке",
            example = "Указанный чат не найден",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String message;

    @Schema(
            description = "Дата и время ошибки",
            example = "2024-01-15T10:30:00",
            requiredMode = Schema.RequiredMode.REQUIRED,
            format = "date-time"
    )
    private LocalDateTime timestamp;
}
