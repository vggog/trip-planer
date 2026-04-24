package trip_planer.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import trip_planer.model.entity.Guide;
import trip_planer.model.entity.Traveler;
import trip_planer.model.entity.Trip;
import trip_planer.model.enums.TripType;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TripRepository extends JpaRepository<Trip,Long>, JpaSpecificationExecutor<Trip> {
    List<Trip> findByGuide(Guide guide);
    List<Trip> findByType(TripType type);
    Page<Trip> findAllByGuide(Pageable pageable, Guide guide);
    Page<Trip> findAllByGuideAndDateFromAfter(Pageable pageable, Guide guide, LocalDateTime now);

    @Query("SELECT t FROM Trip t WHERE t.id IN " +
            "(SELECT b.trip.id FROM Booking b WHERE b.traveler = :traveler)")
    Page<Trip> findAllByTraveler(Pageable pageable, @Param("traveler") Traveler traveler);

    @Query("SELECT t FROM Trip t WHERE t.dateFrom > :now AND t.id IN " +
            "(SELECT b.trip.id FROM Booking b WHERE b.traveler = :traveler)")
    Page<Trip> findAllByTravelerAndDateFromAfter(
            Pageable pageable,
            @Param("traveler") Traveler traveler,
            @Param("now") LocalDateTime now
    );
}
