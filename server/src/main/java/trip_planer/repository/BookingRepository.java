package trip_planer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import trip_planer.model.entity.Booking;
import trip_planer.model.enums.BookingStatus;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByTravelerId(Long travelerId);
    List<Booking> findByTripId(Long tripId);
    boolean existsByTravelerIdAndTripIdAndStatus(Long travelerId, Long tripId, BookingStatus status);
}