package trip_planer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import trip_planer.model.entity.GuideVerificationRequest;
import trip_planer.model.enums.RequestStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface GuideVerificationRequestRepository extends JpaRepository<GuideVerificationRequest,Long> {
    Optional<GuideVerificationRequest> findByGuideId(Long guideId);
    List<GuideVerificationRequest> findByStatus(RequestStatus status);
    boolean existsByGuideIdAndStatus(Long guideId,RequestStatus status);
}
