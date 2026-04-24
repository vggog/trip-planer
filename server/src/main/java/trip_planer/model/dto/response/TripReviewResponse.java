package trip_planer.model.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TripReviewResponse {
    private String text;
    private int rating;
    private Long travelerId;
    private String travelerName;
}
