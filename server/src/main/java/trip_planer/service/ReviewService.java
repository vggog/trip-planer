package trip_planer.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import trip_planer.exception.TripNotFoundException;
import trip_planer.exception.TripReviewAlreadyExistsException;
import trip_planer.exception.UserNotFoundException;
import trip_planer.model.dto.request.TripReviewRequest;
import trip_planer.model.dto.response.TripReviewResponse;
import trip_planer.model.entity.Review;
import trip_planer.model.entity.Traveler;
import trip_planer.model.entity.Trip;
import trip_planer.repository.ReviewRepository;
import trip_planer.repository.TravelerRepository;
import trip_planer.repository.TripRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final TravelerRepository travelerRepository;
    private final TripRepository tripRepository;

    public TripReviewResponse addReview(TripReviewRequest request,Long travelerId){
        Traveler traveler = travelerRepository.findById(travelerId).orElseThrow(()->new UserNotFoundException(travelerId));

        Trip trip = tripRepository.findById(request.getTripId()).orElseThrow(()-> new TripNotFoundException(request.getTripId()));

        if(reviewRepository.existsByTravelerIdAndTripId(traveler.getId(),trip.getId())){
            throw new TripReviewAlreadyExistsException();
        }

        Review review = new Review();
        review.setTrip(trip);
        review.setTraveler(traveler);
        review.setText(request.getText());
        review.setRating(request.getRating());

        Review savedReview = reviewRepository.save(review);

        return mapToDto(savedReview);
    }

    public List<TripReviewResponse> getAllReviews(Long tripId){
        Trip trip = tripRepository.findById(tripId).orElseThrow(()-> new TripNotFoundException(tripId));

        return reviewRepository.findAllByTripId(tripId).stream()
                .map(review -> mapToDto(review))
                .toList();
    }

    private TripReviewResponse mapToDto(Review review){
        return TripReviewResponse.builder()
                .text(review.getText())
                .rating(review.getRating())
                .travelerId(review.getTraveler().getId())
                .travelerName(review.getTraveler().getFirstName()+ " " + review.getTraveler().getLastName())
                .build();
    }
}
