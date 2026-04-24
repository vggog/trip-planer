package trip_planer.model.dto.response;

import lombok.Builder;
import lombok.Data;
import trip_planer.model.enums.RequestStatus;
import trip_planer.model.enums.TripDirection;

import java.util.List;

@Data
@Builder
public class VerificationRequestResponse {
    private Long id;
    private Long guideId;
    private String guideName;
    private String experience;
    private String clubCertificates;
    private TripDirection mainDirection;
    private List<String> skills;
    private RequestStatus status;
    private String adminComment;
}