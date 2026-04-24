package trip_planer.exception;

import org.springframework.http.HttpStatus;

public class GuideNotFoundException extends ApiException {
    public GuideNotFoundException(Long guideId) {
        super(
                HttpStatus.NOT_FOUND, // 404
                "GUIDE_NOT_FOUND",
                "Guide with id " + guideId + " not found"
        );
    }
}