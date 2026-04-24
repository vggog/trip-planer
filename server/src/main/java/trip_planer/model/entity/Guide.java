package trip_planer.model.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "guides")
@PrimaryKeyJoinColumn(name = "user_id")
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class Guide extends User {

    @Column(name = "is_verified", nullable = false)
    private boolean verified=true;
}