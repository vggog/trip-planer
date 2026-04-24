package trip_planer.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import trip_planer.exception.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;
import trip_planer.model.dto.request.TripCreateRequest;
import trip_planer.model.dto.request.TripGetRequest;
import trip_planer.model.dto.response.TripCardResponse;
import trip_planer.model.dto.response.TripResponse;
import trip_planer.model.entity.Guide;
import trip_planer.model.entity.Traveler;
import trip_planer.model.enums.Role;
import trip_planer.service.TripService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trips")
public class TripController {
    private final TripService tripService;
    private final ObjectMapper objectMapper;

    @PostMapping("/create-trip")
    @PreAuthorize("hasRole('Guide')")
    public ResponseEntity<TripResponse> createTrip(
            @AuthenticationPrincipal Guide guide,
            @RequestPart("request") String requestJson,
    @RequestPart (value="photos") List<MultipartFile> photos){
        TripCreateRequest request = objectMapper.readValue(requestJson, TripCreateRequest.class);
        return ResponseEntity.ok(tripService.createTrip(guide.getId(),request,photos));
    }

    @GetMapping
    public ResponseEntity<Page<TripCardResponse>> getTripsWithSort(@ModelAttribute TripGetRequest request){
        return ResponseEntity.ok().body(tripService.getTripsWithSort(request));
    }

    @GetMapping("/{tripId}")
    public ResponseEntity<TripResponse> getTripById(@PathVariable Long tripId){
        if(tripId == null){
            throw new BadRequestException("Invalid trip id");
        }

        return ResponseEntity.ok().body(tripService.getFullTripById(tripId));
    }

    @GetMapping("/guide")
    @PreAuthorize("hasRole('Guide')")
    public ResponseEntity<Page<TripCardResponse>> getTripsForGuide(
            @AuthenticationPrincipal Guide guide,
            @RequestParam(required = false) Integer page
    ){
        return ResponseEntity.ok().body(tripService.getTripsForUser(
                page,
                guide
        ));
    }

    @GetMapping("/traveler")
    public ResponseEntity<Page<TripCardResponse>> getTripsForTraveler(
            @AuthenticationPrincipal Traveler traveler,
            @RequestParam(required = false) Integer page
    ){
        return ResponseEntity.ok().body(tripService.getTripsForUser(
                page,
                traveler
        ));
    }
}
