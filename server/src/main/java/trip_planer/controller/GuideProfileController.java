package trip_planer.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import trip_planer.model.dto.response.GuideDTO;
import trip_planer.model.entity.Guide;
import trip_planer.service.GuideProfileService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/guides/profile")
public class GuideProfileController {
    private final GuideProfileService guideProfileService;

    @GetMapping
    public ResponseEntity<GuideDTO> getMyProfile(@AuthenticationPrincipal Guide guide){
        return ResponseEntity.ok(guideProfileService.getGuideProfile(guide.getId()));
    }

    @PostMapping("/add-avatar")
    public ResponseEntity<GuideDTO> uploadAvatar(@AuthenticationPrincipal Guide guide, @RequestBody MultipartFile file){
        return ResponseEntity.ok(guideProfileService.uploadAvatar(guide.getId(), file));
    }

}
