package ru.diplom.chat_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Краткая информация о чате")
public class ChatShortInfo {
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
            description = "Email гида (админа)",
            example = "guide@gmail.com",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String guideEmail;

    @Schema(
            description = "Количество участников чата",
            example = "10",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private long participantCount;

    @Schema(
            description = "Дата и время сздания чата",
            example = "2024-01-15T10:30:00",
            requiredMode = Schema.RequiredMode.REQUIRED,
            format = "date-time"
    )
    private LocalDateTime createdAt;

    @Schema(
            description = "Количество непрочитанных сообщений (для конкретного пользователя)",
            example = "10",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private long unreadCount;
}
