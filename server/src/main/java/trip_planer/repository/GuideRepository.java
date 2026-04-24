package trip_planer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import trip_planer.model.entity.Guide;

import java.util.List;
import java.util.Optional;

@Repository
public interface GuideRepository extends JpaRepository<Guide, Long> {
    List<Guide> findByVerifiedFalse();
    List<Guide> findByVerifiedTrue();
    Optional<Guide> findByEmail(String email);
}
