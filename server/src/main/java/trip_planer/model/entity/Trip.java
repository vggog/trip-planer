package trip_planer.model.entity;

import jakarta.persistence.*;
import lombok.*;
import trip_planer.model.enums.TripType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trips")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripType type;

    @Column(nullable = false)
    private LocalDateTime dateFrom;

    @Column(nullable = false)
    private LocalDateTime dateTo;

    private String addressFrom;

    private String addressTo;

    @Column(nullable = false)
    private Integer complexity;

    @Column(columnDefinition = "TEXT")
    private String detail;

    private Integer maxParticipants;

    private Double price;

    @Column(columnDefinition = "TEXT")
    private String whatIncluded;

    @Column(columnDefinition = "TEXT")
    private String cancellationTerms;

    private Integer currentParticipants;

    @ManyToOne
    @JoinColumn(name = "guide_id", nullable = false)
    private Guide guide;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TripMedia> media = new ArrayList<>();

    @Column(name = "chat_id")
    private String chatId;

    @PrePersist
    public void prePersist() {
        if (currentParticipants == null) {
            this.currentParticipants = 0;
        }
    }
}