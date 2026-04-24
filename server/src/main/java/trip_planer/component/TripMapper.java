package trip_planer.component;

import org.springframework.stereotype.Component;
import trip_planer.model.dto.response.TripCardResponse;
import trip_planer.model.dto.response.TripResponse;
import trip_planer.model.entity.Trip;
import trip_planer.model.entity.TripMedia;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class TripMapper {
    public TripResponse mapToResponse(Trip trip) {
        List<String> mediaUrls = trip.getMedia() != null
                ? trip.getMedia().stream()
                .map(TripMedia::getUrl)
                .collect(Collectors.toList())
                : new ArrayList<>();

        return TripResponse.builder()
                .id(trip.getId())
                .title(trip.getTitle())
                .type(trip.getType())
                .dateFrom(trip.getDateFrom())
                .dateTo(trip.getDateTo())
                .addressFrom(trip.getAddressFrom())
                .addressTo(trip.getAddressTo())
                .complexity(trip.getComplexity())
                .detail(trip.getDetail())
                .maxParticipants(trip.getMaxParticipants())
                .currentParticipants(trip.getCurrentParticipants())
                .price(trip.getPrice())
                .whatIncluded(trip.getWhatIncluded())
                .cancellationTerms(trip.getCancellationTerms())
                .mediaUrls(mediaUrls)
                .guideName(trip.getGuide().getFirstName() + " " + trip.getGuide().getLastName())
                .guideEmail(trip.getGuide().getEmail())
                .guideId(trip.getGuide().getId())
                .chatId(trip.getChatId())
                .hasAvailableSpots(
                        trip.getMaxParticipants() != null &&
                                trip.getCurrentParticipants() != null &&
                                trip.getCurrentParticipants() < trip.getMaxParticipants()
                )
                .build();
    }

    public TripCardResponse mapToCardResponse(Trip trip){
        return TripCardResponse.builder()
                .id(trip.getId())
                .title(trip.getTitle())
                .type(trip.getType())
                .dateFrom(trip.getDateFrom())
                .dateTo(trip.getDateTo())
                .addressFrom(trip.getAddressFrom())
                .addressTo(trip.getAddressTo())
                .complexity(trip.getComplexity())
                .maxParticipants(trip.getMaxParticipants())
                .currentParticipants(trip.getCurrentParticipants())
                .price(trip.getPrice())
                .cancellationTerms(trip.getCancellationTerms())
                .hasAvailableSpots(
                        trip.getMaxParticipants() != null &&
                                trip.getCurrentParticipants() != null &&
                                trip.getCurrentParticipants() < trip.getMaxParticipants()
                )
                .previewImage(trip.getMedia() != null
                        ? trip.getMedia().stream()
                        .map(TripMedia::getUrl)
                        .findFirst().get()
                        : null)
                .build();

    }
}
