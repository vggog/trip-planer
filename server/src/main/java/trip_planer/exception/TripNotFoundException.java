package trip_planer.exception;

import org.springframework.http.HttpStatus;

public class TripNotFoundException extends ApiException {
    public TripNotFoundException(Long id) {
        super(
                HttpStatus.NOT_FOUND, //404
                "TRIP_NOT_FOUND",
                "Trip with id " + id + " not found"
        );
    }

}
