package trip_planer.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trip_planer.exception.*;
import trip_planer.model.dto.response.GuideDTO;
import trip_planer.model.entity.Guide;
import trip_planer.model.entity.GuideVerificationRequest;
import trip_planer.model.enums.RequestStatus;
import trip_planer.repository.GuideRepository;
import trip_planer.repository.GuideVerificationRequestRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GuideVerificationService {

    private final GuideRepository guideRepository;
    private final GuideVerificationRequestRepository requestRepository;

    @Transactional
    public GuideDTO approveGuideVerification(Long guideId) {
        Guide guide = guideRepository.findById(guideId)
                .orElseThrow(() -> new GuideNotFoundException(guideId));

        GuideVerificationRequest request = requestRepository.findByGuideId(guideId)
                .orElseThrow(() -> new VerificationRequestNotFoundException(guideId));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new NoActiveVerificationRequestException(guideId);
        }

        guide.setVerified(true);
        request.setStatus(RequestStatus.APPROVED);

        Guide savedGuide = guideRepository.save(guide);
        requestRepository.save(request);

        return convertToDTO(savedGuide);
    }

    @Transactional
    public GuideDTO rejectGuideVerification(Long guideId, String comment) {
        Guide guide = guideRepository.findById(guideId)
                .orElseThrow(() -> new GuideNotFoundException(guideId));

        GuideVerificationRequest request = requestRepository.findByGuideId(guideId)
                .orElseThrow(() -> new VerificationRequestNotFoundException(guideId));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new NoActiveVerificationRequestException(guideId);
        }

        guide.setVerified(false);
        request.setStatus(RequestStatus.REJECTED);
        request.setAdminComment(comment);

        Guide savedGuide = guideRepository.save(guide);
        requestRepository.save(request);

        return convertToDTO(savedGuide);
    }

    public List<GuideDTO> getPendingGuides() {
        return guideRepository.findByVerifiedFalse().stream()
                .filter(guide -> requestRepository.findByGuideId(guide.getId())
                        .map(r -> r.getStatus() == RequestStatus.PENDING)
                        .orElse(false))
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<GuideDTO> getVerifiedGuides() {
        return guideRepository.findByVerifiedTrue().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public GuideDTO getGuideById(Long guideId) {
        Guide guide = guideRepository.findById(guideId)
                .orElseThrow(() -> new GuideNotFoundException(guideId));
        return convertToDTO(guide);
    }

    private GuideDTO convertToDTO(Guide guide) {
        return GuideDTO.builder()
                .id(guide.getId())
                .email(guide.getEmail())
                .firstName(guide.getFirstName())
                .lastName(guide.getLastName())
                .phoneNumber(guide.getPhoneNumber())
                .verified(guide.isVerified())
                .build();
    }
}