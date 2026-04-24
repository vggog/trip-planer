package trip_planer.model.dto.request;

import lombok.Data;
import trip_planer.model.enums.TripType;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TripCreateRequest {
    private String title;
    private TripType type;
    private LocalDateTime dateFrom;
    private LocalDateTime dateTo;
    private String addressFrom;
    private String addressTo;
    private Integer complexity;
    private String detail;
    private Integer maxParticipants;
    private Double price;
    private String whatIncluded;
    private String cancellationTerms;
}