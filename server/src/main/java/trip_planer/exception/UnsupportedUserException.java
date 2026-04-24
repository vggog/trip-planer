package trip_planer.exception;

import org.springframework.http.HttpStatus;

public class UnsupportedUserException extends ApiException{

    public UnsupportedUserException(String message) {
        super(
                HttpStatus.BAD_REQUEST,
                "UNSUPPORTED_USER",
                message);
    }
}
