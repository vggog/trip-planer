package trip_planer.exception;

import org.springframework.http.HttpStatus;

public class VerificationRequestAlreadyExistsException extends ApiException {
    public VerificationRequestAlreadyExistsException(Long guideId) {
        super(
                HttpStatus.BAD_REQUEST,// 400
                "VERIFICATION_REQUEST_ALREADY_EXISTS",
                "Guide with id " + guideId + " already has a pending verification request"
        );
    }
}