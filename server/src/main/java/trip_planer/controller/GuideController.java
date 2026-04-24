package trip_planer.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trip_planer.exception.UserNotFoundException;
import trip_planer.model.dto.response.TripCardResponse;
import trip_planer.model.entity.Guide;
import trip_planer.repository.GuideRepository;
import trip_planer.service.TripService;

@RestController
@RequestMapping("/api/guide")
@RequiredArgsConstructor
public class GuideController {
    private final TripService tripService;
    private final GuideRepository guideRepository;

    @GetMapping("/{guideId}/trips")
    public ResponseEntity<Page<TripCardResponse>> getGuideTrips(
            @PathVariable Long guideId,
            @RequestParam(required = false) Integer page
    ){
        Guide guide = guideRepository.findById(guideId)
                .orElseThrow(() -> new UserNotFoundException("Guide not found"));
        return ResponseEntity.ok().body(tripService.getTripsForUser(page, guide));
    }
}

