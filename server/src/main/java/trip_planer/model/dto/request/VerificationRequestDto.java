package trip_planer.model.dto.request;

import lombok.Data;

import trip_planer.model.enums.TripDirection;

import java.util.List;

@Data
public class VerificationRequestDto {
    private String experience;
    private String clubCertificates;
    private TripDirection mainDirection;
    private List<String> skills;
}