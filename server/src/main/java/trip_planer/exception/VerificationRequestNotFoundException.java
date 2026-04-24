package trip_planer.exception;

import org.springframework.http.HttpStatus;

public class VerificationRequestNotFoundException extends ApiException {
    public VerificationRequestNotFoundException(Long guideId) {
        super(
                HttpStatus.NOT_FOUND, // 404
                "VERIFICATION_REQUEST_NOT_FOUND",
                "Verification request for guide with id " + guideId + " not found"
        );
    }
}