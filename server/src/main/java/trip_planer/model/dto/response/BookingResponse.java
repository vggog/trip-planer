package trip_planer.model.dto.response;

import lombok.Builder;
import lombok.Data;
import trip_planer.model.enums.BookingStatus;

import java.time.LocalDateTime;

@Data
@Builder
public class BookingResponse {
    private Long id;
    private Long tripId;
    private String tripTitle;
    private Long travelerId;
    private String travelerName;
    private Double totalPrice;
    private LocalDateTime bookingDate;
    private BookingStatus status;
}
