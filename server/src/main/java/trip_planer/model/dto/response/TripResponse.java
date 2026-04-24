package trip_planer.model.dto.response;

import lombok.Builder;
import lombok.Data;
import trip_planer.model.enums.TripType;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class TripResponse {
    private Long id;
    private String title;
    private TripType type;
    private LocalDateTime dateFrom;
    private LocalDateTime dateTo;
    private String addressFrom;
    private String addressTo;
    private Integer complexity;
    private String detail;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private Double price;
    private String whatIncluded;
    private String cancellationTerms;
    private List<String> mediaUrls;
    private String guideName;
    private String guideEmail;
    private Long guideId;
    private String chatId;
    private boolean hasAvailableSpots;
}