package trip_planer.model.entity;

import jakarta.persistence.*;
import lombok.*;
import trip_planer.model.enums.RequestStatus;
import trip_planer.model.enums.TripDirection;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "guide_verification_requests")
@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
public class GuideVerificationRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name="guide_id", nullable = false)
    private Guide guide;

    @Column(columnDefinition = "TEXT")
    private String experience;

    private String clubCertificates;

    @Enumerated(EnumType.STRING)
    private TripDirection mainDirection;

    @ElementCollection
    @CollectionTable(
            name = "requests",
            joinColumns = @JoinColumn(name = "request_id")
    )

    private List<String> skills = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private RequestStatus status;

    private String adminComment;
}
