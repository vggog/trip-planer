package trip_planer.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "reviews")
@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String text;

    @Column(nullable = false)
    private int rating;

    @ManyToOne
    @JoinColumn(name = "traveler_id",nullable = false)
    private Traveler traveler;

    @ManyToOne
    @JoinColumn(name="trip_id",nullable = false)
    private Trip trip;
}
