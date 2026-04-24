package trip_planer.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import trip_planer.model.dto.request.VerificationRequestDto;
import trip_planer.model.dto.response.VerificationRequestResponse;
import trip_planer.model.entity.Guide;
import trip_planer.service.GuideVerificationRequestService;

@RestController
@RequestMapping("/api/guide/verification-request")
@RequiredArgsConstructor
public class GuideVerificationRequestController {
    private final GuideVerificationRequestService requestService;

    @PostMapping
    public ResponseEntity<VerificationRequestResponse> submitRequest(@AuthenticationPrincipal Guide guide,
                                                                     @RequestBody VerificationRequestDto dto){
        return ResponseEntity.ok(requestService.submitRequest(guide.getId(),dto));
    }
}
