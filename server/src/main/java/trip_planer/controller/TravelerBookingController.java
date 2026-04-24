package trip_planer.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import trip_planer.model.dto.request.BookingRequest;
import trip_planer.model.dto.response.BookingResponse;
import trip_planer.model.entity.Traveler;
import trip_planer.service.BookingService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/travelers/bookings")
public class TravelerBookingController {
    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @AuthenticationPrincipal Traveler traveler,
            @RequestBody BookingRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(traveler.getId(),request));
    }
}
