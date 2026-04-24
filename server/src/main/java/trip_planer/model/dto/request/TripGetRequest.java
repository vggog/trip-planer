package trip_planer.model.dto.request;

import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;
import trip_planer.model.enums.TripType;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TripGetRequest {
    private Integer page;
    private Integer size;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDate dateFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDate dateTo;

    private Integer durationDays;

    private TripType type;

    private Double minPrice;
    private Double maxPrice;

    private Boolean sortByPrice;
    private Boolean sortByDateFrom;

}
