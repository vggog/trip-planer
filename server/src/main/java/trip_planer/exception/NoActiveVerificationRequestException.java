package trip_planer.exception;

import org.springframework.http.HttpStatus;

public class NoActiveVerificationRequestException extends ApiException {
    public NoActiveVerificationRequestException(Long guideId) {
        super(
                HttpStatus.BAD_REQUEST,  // 400
                "NO_ACTIVE_VERIFICATION_REQUEST",
                "There is no active verification request for guide with id " + guideId
        );
    }
}