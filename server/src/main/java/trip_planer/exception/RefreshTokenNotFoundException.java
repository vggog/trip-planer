package trip_planer.exception;

import org.springframework.http.HttpStatus;

public class RefreshTokenNotFoundException extends ApiException {
    public RefreshTokenNotFoundException(String token) {
        super(
                HttpStatus.NOT_FOUND, //404
                "REFRESH_TOKEN_NOT_FOUND",
                "Refresh token not found"
        );
    }
}