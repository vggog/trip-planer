package trip_planer.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import trip_planer.model.enums.Role;
import trip_planer.util.SecurityConstants;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    private String type = SecurityConstants.TOKEN_TYPE;
    private Role role;
}