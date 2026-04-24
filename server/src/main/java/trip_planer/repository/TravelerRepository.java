package trip_planer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import trip_planer.model.entity.Traveler;

@Repository
public interface TravelerRepository extends JpaRepository<Traveler,Long> {
}
