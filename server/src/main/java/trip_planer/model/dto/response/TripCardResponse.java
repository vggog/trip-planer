package trip_planer.model.dto.response;

import lombok.Builder;
import lombok.Data;
import trip_planer.model.enums.TripType;

import java.time.LocalDateTime;

@Data
@Builder
public class TripCardResponse {
    private Long id;
    private String title;
    private TripType type;
    private LocalDateTime dateFrom;
    private LocalDateTime dateTo;
    private String addressFrom;
    private String addressTo;
    private Integer complexity;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private Double price;
    private String cancellationTerms;
    private boolean hasAvailableSpots;
    private String previewImage;
}
