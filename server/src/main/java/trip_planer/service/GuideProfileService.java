package trip_planer.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import trip_planer.exception.UserNotFoundException;
import trip_planer.model.dto.response.GuideDTO;
import trip_planer.model.entity.Guide;
import trip_planer.repository.GuideRepository;
import trip_planer.model.dto.response.VerificationRequestResponse;

@Service
@RequiredArgsConstructor
public class GuideProfileService {
    private final GuideRepository guideRepository;
    private final FileStorageService fileStorageService;
    private final GuideVerificationRequestService requestService;

    public GuideDTO getGuideProfile(Long guideId) {
        Guide guide = guideRepository.findById(guideId)
                .orElseThrow(() -> new UserNotFoundException("Guide not found"));

        VerificationRequestResponse requestResponse = requestService
                .getRequestByGuideId(guideId)
                .orElse(null);

        return mapToDto(guide, requestResponse);
    }

    @Transactional
    public GuideDTO uploadAvatar(Long guideId, MultipartFile avatar){
        Guide guide = guideRepository.findById(guideId).orElseThrow(()-> new UserNotFoundException("Guide not found"));

        String relativePath = (fileStorageService.storeAvatar(avatar,guideId));
        String avatarUrl = fileStorageService.getFileUrl(relativePath);

        guide.setAvatarUrl(avatarUrl);

        Guide savedGuide = guideRepository.save(guide);
        return getGuideProfile(savedGuide.getId());
    }

    private GuideDTO mapToDto(Guide guide,VerificationRequestResponse requestResponse){
        return GuideDTO.builder()
                .id(guide.getId())
                .email(guide.getEmail())
                .firstName(guide.getFirstName())
                .lastName(guide.getLastName())
                .phoneNumber(guide.getPhoneNumber())
                .verified(guide.isVerified())
                .avatarUrl(guide.getAvatarUrl())
                .status(requestResponse != null ? requestResponse.getStatus() : null)
                .build();
    }
}
