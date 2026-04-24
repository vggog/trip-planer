package ru.diplom.chat_api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import ru.diplom.chat_api.dto.ChatResponse;
import ru.diplom.chat_api.dto.ChatShortInfo;
import ru.diplom.chat_api.dto.CreateChatRequest;
import ru.diplom.chat_api.dto.ErrorResponse;
import ru.diplom.chat_api.model.Chat;
import ru.diplom.chat_api.model.enums.ParticipantRole;
import ru.diplom.chat_api.service.ChatService;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
@Tag(name = "чат", description = "API для управления чатами")
@SecurityRequirement(name = "bearerAuth")
public class ChatController {

    private final ChatService chatService;

    private final SimpMessagingTemplate messagingTemplate;

    @PostMapping
    @Operation(
            summary = "Создать чат",
            description = "Создает новый чат и добавляет первого учатсника (админа) автоматически"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Успешное создание чата",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ChatResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Чат уже существует",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Неавторизованный пользователь",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    public ResponseEntity<ChatResponse> createChat(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные для создания чата",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CreateChatRequest.class))
            )
            @RequestBody CreateChatRequest request,
            Principal principal
    ){
        Chat chat = chatService.createChat(request, principal.getName());
        ChatResponse response = chatService.getFullChat(chat.getId(), principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{chatId}/participants")
    @Operation(
            summary = "Добавление нового пользователя",
            description = "Добавляет нового участника в существующий чат"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Успешное добавление участника",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Участник уже состоит в чате",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Неавторизованный пользователь",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    public ResponseEntity<?> addParticipant(
            @Parameter(description = "id чата", example = "trip-1")
            @PathVariable String chatId,
            Principal principal
    ){
        boolean isJoin = chatService.addParticipant(chatId, principal.getName(), ParticipantRole.TOURIST);

        if(isJoin) {
            messagingTemplate.convertAndSend(
                    "/topic/chat/" + chatId + "/system",
                    "Пользователь " + principal.getName() + " присоединился к чату"
            );

            return ResponseEntity.status(HttpStatus.CREATED).build();
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }

    @DeleteMapping("/{chatId}/participants")
    @Operation(
            summary = "Удаление учатсника из чата",
            description = "Удаляет участника из существующего чат"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Успешное удаление участника",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Указанного чата нет",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Неавторизованный пользователь",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    public ResponseEntity<?> leaveChat(
            @Parameter(description = "id чата", example = "trip-1")
            @PathVariable String chatId,
            Principal principal
    ){
        chatService.removeParticipant(chatId, principal.getName());

        messagingTemplate.convertAndSend(
                "/topic/chat/" + chatId + "/system",
                "Пользователь " + principal.getName() + " покинул чат"
        );

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/{chatId}")
    @Operation(
            summary = "Удаление чата",
            description = "Удаляет чат из бд"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Успешное удаление чата",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Указанного чата нет",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Неавторизованный пользователь",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    public ResponseEntity<?> deleteChat(
            @Parameter(description = "id чата", example = "trip-1")
            @PathVariable String chatId
    ){
        chatService.deleteChat(chatId);

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/info/{chatId}")
    @Operation(
            summary = "Получение полной информации о чате",
            description = "Получает полную инофрмацию о чате по id"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Успешное получение информации",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ChatResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Указанного чата нет",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Неавторизованный пользователь",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    public ResponseEntity<ChatResponse> getChat(
            @Parameter(description = "id чата", example = "trip-1")
            @PathVariable String chatId,
            Principal principal
    ){
        return ResponseEntity.status(HttpStatus.OK).body(chatService.getFullChat(chatId, principal.getName()));
    }

    @GetMapping("/short-info/{chatId}")
    @Operation(
            summary = "Получение краткой информации о чате",
            description = "Получает краткую инофрмацию о чате по id"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Успешное получение информации",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ChatShortInfo.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Указанного чата нет",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Неавторизованный пользователь",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    public ResponseEntity<ChatShortInfo> getShortInfoOfChat(
            @Parameter(description = "id чата", example = "trip-1")
            @PathVariable String chatId,
            Principal principal
    ){
        ChatShortInfo info = chatService.getShortInfo(chatId, principal.getName());

        return ResponseEntity.status(HttpStatus.OK).body(info);
    }

    @GetMapping
    @Operation(
            summary = "Получение информации о всех чатах",
            description = "Получает краткую инофрмацию о всех чатах, в которых есть данный текущий пользователь"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Успешное получение информации о чатах",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = ChatShortInfo.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Неавторизованный пользователь",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    public ResponseEntity<List<ChatShortInfo>> getAllChatsOfParticipant(Principal principal){
        return ResponseEntity.status(HttpStatus.OK).body(
                chatService.getAllChatsOfParticipant(principal.getName())
        );
    }
}
