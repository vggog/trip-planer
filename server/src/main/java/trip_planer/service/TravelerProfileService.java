package trip_planer.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import trip_planer.exception.UserNotFoundException;
import trip_planer.model.dto.response.TravelerDTO;
import trip_planer.model.entity.Traveler;
import trip_planer.repository.TravelerRepository;

@Service
@RequiredArgsConstructor
public class TravelerProfileService {
    private final TravelerRepository travelerRepository;
    private final FileStorageService fileStorageService;

    public TravelerDTO getTravelerProfile(Long travelerId){
        Traveler traveler = travelerRepository.findById(travelerId).orElseThrow(()-> new UserNotFoundException("Traveler not found"));
        return mapToDto(traveler);
    }


    public TravelerDTO uploadAvatar(Long travelerId, MultipartFile avatar){
        Traveler traveler = travelerRepository.findById(travelerId).orElseThrow(()-> new UserNotFoundException("Traveler not found"));

        String relativePath = (fileStorageService.storeAvatar(avatar,travelerId));
        String avatarUrl = fileStorageService.getFileUrl(relativePath);

        traveler.setAvatarUrl(avatarUrl);

        Traveler savedTraveler = travelerRepository.save(traveler);
        return mapToDto(savedTraveler);
    }

    private TravelerDTO mapToDto(Traveler traveler){
        return TravelerDTO.builder()
                .id(traveler.getId())
                .email(traveler.getEmail())
                .firstName(traveler.getFirstName())
                .lastName(traveler.getLastName())
                .avatarUrl(traveler.getAvatarUrl())
                .phoneNumber(traveler.getPhoneNumber())
                .build();
    }
}
