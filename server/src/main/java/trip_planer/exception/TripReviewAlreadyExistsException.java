package trip_planer.exception;

import org.springframework.http.HttpStatus;

public class TripReviewAlreadyExistsException extends ApiException{
    public TripReviewAlreadyExistsException(){
        super(HttpStatus.BAD_REQUEST,// 400
                "REVIEW_ALREADY_EXISTS",
                "You already have review in this trip"
        );
    }
}
