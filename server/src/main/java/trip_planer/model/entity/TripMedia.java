package trip_planer.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "trip_media")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @Column(nullable = false)
    private String url;
}