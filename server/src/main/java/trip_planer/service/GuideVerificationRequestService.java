package trip_planer.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trip_planer.exception.*;
import trip_planer.model.dto.request.VerificationRequestDto;
import trip_planer.model.dto.response.VerificationRequestResponse;
import trip_planer.model.entity.Guide;
import trip_planer.model.entity.GuideVerificationRequest;
import trip_planer.model.enums.RequestStatus;
import trip_planer.repository.GuideRepository;
import trip_planer.repository.GuideVerificationRequestRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GuideVerificationRequestService {

    private final GuideVerificationRequestRepository requestRepository;
    private final GuideRepository guideRepository;

    @Transactional
    public VerificationRequestResponse submitRequest(Long guideId, VerificationRequestDto dto) {
        Guide guide = guideRepository.findById(guideId)
                .orElseThrow(() -> new GuideNotFoundException(guideId));

        if (requestRepository.existsByGuideIdAndStatus(guideId, RequestStatus.PENDING)) {
            throw new VerificationRequestAlreadyExistsException(guideId);

        }

        GuideVerificationRequest request = GuideVerificationRequest.builder()
                .guide(guide)
                .experience(dto.getExperience())
                .clubCertificates(dto.getClubCertificates())
                .mainDirection(dto.getMainDirection())
                .skills(dto.getSkills())
                .status(RequestStatus.PENDING)
                .build();

        GuideVerificationRequest saved = requestRepository.save(request);
        return mapToResponse(saved);
    }

    public Optional<VerificationRequestResponse> getRequestByGuideId(Long guideId) {
        if (!guideRepository.existsById(guideId)) {
            throw new GuideNotFoundException(guideId);
        }
        return requestRepository.findByGuideId(guideId)
                .map(this::mapToResponse);
    }

    public List<VerificationRequestResponse> getRequestsByStatus(String status) {
        RequestStatus requestStatus = RequestStatus.valueOf(status);
        return requestRepository.findByStatus(requestStatus)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private VerificationRequestResponse mapToResponse(GuideVerificationRequest request) {
        return VerificationRequestResponse.builder()
                .id(request.getId())
                .guideId(request.getGuide().getId())
                .guideName(request.getGuide().getFirstName() + " " + request.getGuide().getLastName())
                .experience(request.getExperience())
                .clubCertificates(request.getClubCertificates())
                .mainDirection(request.getMainDirection())
                .skills(request.getSkills())
                .status(request.getStatus())
                .adminComment(request.getAdminComment())
                .build();
    }
}