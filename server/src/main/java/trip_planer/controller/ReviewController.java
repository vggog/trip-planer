package trip_planer.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import trip_planer.model.dto.request.TripReviewRequest;
import trip_planer.model.dto.response.TripReviewResponse;
import trip_planer.model.entity.Traveler;
import trip_planer.service.ReviewService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;

    @GetMapping("/{tripId}")
    public ResponseEntity<List<TripReviewResponse>> getAllReviews(@PathVariable Long tripId){
        return ResponseEntity.ok(reviewService.getAllReviews(tripId));
    }

    @PostMapping("/add-review")
    public ResponseEntity<TripReviewResponse> addReview(@RequestBody TripReviewRequest request,
                                                        @AuthenticationPrincipal Traveler traveler){
        return ResponseEntity.ok(reviewService.addReview(request,traveler.getId()));
    }

}
