package trip_planer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import trip_planer.model.entity.Review;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review,Long> {
    List<Review> findAllByTripId(Long tripId);
    boolean existsByTravelerIdAndTripId(Long travelerId, Long tripId);
}
