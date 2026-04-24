package trip_planer.model.dto.request;

import lombok.Data;

@Data
public class TripReviewRequest {
    private Long tripId;
    private String text;
    private int rating;
}
