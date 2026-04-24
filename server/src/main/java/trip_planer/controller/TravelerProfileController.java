package trip_planer.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import trip_planer.model.dto.response.TravelerDTO;
import trip_planer.model.entity.Traveler;
import trip_planer.service.TravelerProfileService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/travelers/profile")
public class TravelerProfileController {
    private final TravelerProfileService travelerProfileService;

    @GetMapping
    public ResponseEntity<TravelerDTO> getMyProfile(@AuthenticationPrincipal Traveler traveler){
        return ResponseEntity.ok(travelerProfileService.getTravelerProfile(traveler.getId()));
    }

    @PostMapping("/add-avatar")
    public ResponseEntity<TravelerDTO> uploadAvatar(@AuthenticationPrincipal Traveler traveler, MultipartFile avatar){
        return ResponseEntity.ok(travelerProfileService.uploadAvatar(traveler.getId(),avatar));
    }
}
