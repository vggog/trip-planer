package trip_planer.model.dto.chat;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatShortInfoResponse {
    private String tripName;
    private String guideEmail;
    private long participantCount;
    private LocalDateTime createdAt;
    private long unreadCount;
}
