package trip_planer.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trip_planer.model.dto.request.ReviewRequestDto;
import trip_planer.model.dto.response.GuideDTO;
import trip_planer.model.dto.response.VerificationRequestResponse;
import trip_planer.service.GuideVerificationRequestService;
import trip_planer.service.GuideVerificationService;

import java.util.List;

@RestController
@RequestMapping("/api/admin/verification")
@RequiredArgsConstructor
public class GuideVerificationController {

    private final GuideVerificationService verificationService;
    private final GuideVerificationRequestService requestService;

    @PostMapping("/guides/{guideId}/approve")
    public ResponseEntity<GuideDTO> approveGuide(@PathVariable Long guideId) {
        return ResponseEntity.ok(verificationService.approveGuideVerification(guideId));
    }

    @PostMapping("/guides/{guideId}/reject")
    public ResponseEntity<GuideDTO> rejectGuide(
            @PathVariable Long guideId,
            @RequestBody ReviewRequestDto dto) {
        return ResponseEntity.ok(verificationService.rejectGuideVerification(guideId, dto.getAdminComment()));
    }

    @GetMapping("/guides/pending")
    public ResponseEntity<List<GuideDTO>> getPendingGuides() {
        return ResponseEntity.ok(verificationService.getPendingGuides());
    }

    @GetMapping("/guides/verified")
    public ResponseEntity<List<GuideDTO>> getVerifiedGuides() {
        return ResponseEntity.ok(verificationService.getVerifiedGuides());
    }

    @GetMapping("/guides/{guideId}")
    public ResponseEntity<GuideDTO> getGuide(@PathVariable Long guideId) {
        return ResponseEntity.ok(verificationService.getGuideById(guideId));
    }

    @GetMapping("/requests/pending")
    public ResponseEntity<List<VerificationRequestResponse>> getPendingRequests() {
        return ResponseEntity.ok(requestService.getRequestsByStatus("PENDING"));
    }

    @GetMapping("/requests/approved")
    public ResponseEntity<List<VerificationRequestResponse>> getApprovedRequests() {
        return ResponseEntity.ok(requestService.getRequestsByStatus("APPROVED"));
    }

    @GetMapping("/requests/rejected")
    public ResponseEntity<List<VerificationRequestResponse>> getRejectedRequests() {
        return ResponseEntity.ok(requestService.getRequestsByStatus("REJECTED"));
    }

}
