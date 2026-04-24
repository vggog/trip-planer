package trip_planer.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import trip_planer.configuration.RabbitConfig;
import trip_planer.exception.BadRequestException;
import trip_planer.exception.TripNotFoundException;
import trip_planer.exception.UserNotFoundException;
import trip_planer.model.dto.chat.AddParticipantRequest;
import trip_planer.model.dto.request.BookingRequest;
import trip_planer.model.dto.response.BookingResponse;
import trip_planer.model.entity.Booking;
import trip_planer.model.entity.Traveler;
import trip_planer.model.entity.Trip;
import trip_planer.model.enums.BookingStatus;
import trip_planer.repository.BookingRepository;
import trip_planer.repository.TravelerRepository;
import trip_planer.repository.TripRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {
    private final BookingRepository bookingRepository;
    private final TravelerRepository travelerRepository;
    private final TripRepository tripRepository;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public BookingResponse createBooking(Long travelerId, BookingRequest request){
        Traveler traveler = travelerRepository.findById(travelerId).orElseThrow(()-> new UserNotFoundException(travelerId));

        Trip trip = tripRepository.findById(request.getTripId()).orElseThrow(()->new TripNotFoundException(request.getTripId()));

        if(bookingRepository.existsByTravelerIdAndTripIdAndStatus(travelerId,trip.getId(), BookingStatus.ACTIVE)){
            throw new BadRequestException("You already have booking in this trip");
        }

        long activeBookings = bookingRepository.findByTripId(trip.getId()).stream()
                .filter(b -> b.getStatus() == BookingStatus.ACTIVE)
                .count();

        if (activeBookings >= trip.getMaxParticipants()) {
            throw new BadRequestException("There are no empty seats on this trip");
        }

        Booking booking = Booking.builder()
                .trip(trip)
                .traveler(traveler)
                .bookingDate(LocalDateTime.now())
                .status(BookingStatus.ACTIVE)
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        trip.setCurrentParticipants((int) (activeBookings + 1));
        tripRepository.save(trip);

        sendAddParticipantToChat(trip.getChatId(),traveler.getEmail(), trip.getTitle());

        log.info("Traveler {} booked trip {}", travelerId, trip.getId());

        return mapToResponse(savedBooking);
    }

    private void sendAddParticipantToChat(String chatId, String travelerEmail, String tripName) {
        try {
            AddParticipantRequest request = new AddParticipantRequest();
            request.setChatId(chatId);
            request.setTravelerEmail(travelerEmail);
            request.setTripName(tripName);

            rabbitTemplate.convertAndSend(
                RabbitConfig.TRIP_EXCHANGE,
                RabbitConfig.CHAT_ADD_PARTICIPANT_ROUTING_KEY,
                request
            );
            log.info("Запрос на добавление участника {} в чат {} отправлен в очередь", 
                     travelerEmail, chatId);
        } catch (Exception e) {
            log.error("Ошибка отправки запроса на добавление участника в RabbitMQ: {}", e.getMessage());
        }
    }

    private BookingResponse mapToResponse(Booking booking) {
        return BookingResponse.builder()
                .id(booking.getId())
                .tripId(booking.getTrip().getId())
                .tripTitle(booking.getTrip().getTitle())
                .totalPrice(booking.getTrip().getPrice())
                .travelerId(booking.getTraveler().getId())
                .travelerName(booking.getTraveler().getFirstName() + " " + booking.getTraveler().getLastName())
                .bookingDate(booking.getBookingDate())
                .status(booking.getStatus())
                .build();
    }
}