package trip_planer.service;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import trip_planer.component.TripMapper;
import trip_planer.exception.UnauthorizedException;
import trip_planer.exception.UnsupportedUserException;
import trip_planer.exception.UserNotFoundException;
import trip_planer.model.dto.chat.CreateChatRequest;
import trip_planer.exception.BadRequestException;
import trip_planer.model.dto.request.TripCreateRequest;
import trip_planer.model.dto.request.TripGetRequest;
import trip_planer.model.dto.response.TripCardResponse;
import trip_planer.model.dto.response.TripResponse;
import trip_planer.model.entity.*;
import trip_planer.model.enums.Role;
import trip_planer.repository.GuideRepository;
import trip_planer.repository.TripRepository;
import trip_planer.repository.specification.TripSpecifications;
import trip_planer.util.PageProperties;
import trip_planer.util.TripFieldsName;
import trip_planer.util.ChatApiConstants;
import org.springframework.amqp.rabbit.core.RabbitTemplate; // ДОБАВИТЬ ЭТО
import trip_planer.configuration.RabbitConfig;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripService {
    private static final int TRIPS_PUBLIC_PAGE_SIZE = 6;

    private final TripRepository tripRepository;
    private final GuideRepository guideRepository;

    @Qualifier("interceptingRestTemplate")
    // private final RestTemplate restTemplate;
    private final FileStorageService fileStorageService;
    private final TripMapper tripMapper;

    private final RabbitTemplate rabbitTemplate;

    @Value("${chat-api.url}")
    private String chatApiBaseUrl;



    @Transactional
    public TripResponse createTrip(Long guideId, TripCreateRequest request, List<MultipartFile> files) {
        Guide guide = guideRepository.findById(guideId)
                .orElseThrow(() -> new UserNotFoundException(guideId));

        if (!guide.isVerified()) {
            throw new UnauthorizedException("Only verified guides can create trips");
        }

        Trip trip = Trip.builder()
                .title(request.getTitle())
                .type(request.getType())
                .dateFrom(request.getDateFrom())
                .dateTo(request.getDateTo())
                .addressFrom(request.getAddressFrom())
                .addressTo(request.getAddressTo())
                .complexity(request.getComplexity())
                .detail(request.getDetail())
                .maxParticipants(request.getMaxParticipants())
                .price(request.getPrice())
                .whatIncluded(request.getWhatIncluded())
                .cancellationTerms(request.getCancellationTerms())
                .currentParticipants(0)
                .guide(guide)
                .build();

        Trip savedTrip = tripRepository.save(trip);

        final Trip finalTrip = savedTrip;

        if (files != null && !files.isEmpty()) {
            List<TripMedia> mediaList = files.stream()
                    .map(file -> {
                        String relativePath = fileStorageService.storeTripMedia(file, finalTrip.getId());
                        String fileUrl = fileStorageService.getFileUrl(relativePath);

                        return TripMedia.builder()
                                .url(fileUrl)
                                .trip(finalTrip)
                                .build();
                    })
                    .collect(Collectors.toList());

            finalTrip.setMedia(mediaList);
            savedTrip = tripRepository.save(finalTrip);
        }

        String chatId = "trip-" + savedTrip.getId();
        savedTrip.setChatId(chatId);
        tripRepository.save(savedTrip);

        // Trip savedTrip = tripRepository.save(trip);
        // String chatId = "trip-" + savedTrip.getId();
        // savedTrip.setChatId(chatId);
        // tripRepository.save(savedTrip);

        // Отправляем сообщение в RabbitMQ
        try {
            CreateChatRequest chatMessage = new CreateChatRequest();
            chatMessage.setId(chatId);
            chatMessage.setTripName(savedTrip.getTitle());
            chatMessage.setCreatorEmail(guide.getEmail()); // Важно передать, кто создает

            rabbitTemplate.convertAndSend(
                RabbitConfig.TRIP_EXCHANGE, 
                RabbitConfig.CHAT_CREATE_ROUTING_KEY, 
                chatMessage
            );
            log.info("Запрос на создание чата {} отправлен в очередь", chatId);
        } catch (Exception e) {
            log.error("Ошибка отправки в RabbitMQ: {}", e.getMessage());
        }   

        return tripMapper.mapToResponse(savedTrip);
    }

    @Transactional(readOnly = true)
    public Page<TripCardResponse> getTripsWithSort(TripGetRequest request){

        int pageNumber = PageProperties.getPage(request.getPage());
        int pageSize = request.getSize() != null && request.getSize() > 0
                ? request.getSize()
                : TRIPS_PUBLIC_PAGE_SIZE;

        Sort sort = buildSort(request);

        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

        Specification<Trip> specification = buildSpecification(request);

        Page<Trip> tripsPage= tripRepository.findAll(specification, pageable);

        return tripsPage.map(tripMapper::mapToCardResponse);
    }

    private Sort buildSort(TripGetRequest request){
        List<Sort.Order> orders = new ArrayList<>();

        if(request.getSortByPrice() != null && request.getSortByPrice()){
            orders.add(new Sort.Order(Sort.Direction.ASC, TripFieldsName.PRICE));
        }
        if(request.getSortByDateFrom() != null && request.getSortByDateFrom()){
            orders.add(new Sort.Order(Sort.Direction.ASC, TripFieldsName.DATE_FROM));
        }
        // if there is no sorting
        if(orders.isEmpty()){
            orders.add(new Sort.Order(Sort.Direction.ASC, TripFieldsName.ID));
        }

        return Sort.by(orders);
    }

    private Specification<Trip> buildSpecification(TripGetRequest request){
        Specification<Trip> specification = Specification.where(
                TripSpecifications.hasNotStartedYet(LocalDateTime.now()));

        if(request.getDateFrom() != null){
            specification = specification.and(TripSpecifications.hasDateFrom(request.getDateFrom()));
        }
        if(request.getDateTo() != null){
            specification = specification.and(TripSpecifications.hasDateTo(request.getDateTo()));
        }
        if(request.getDurationDays() != null){
            specification = specification.and(TripSpecifications.hasDurationDays(request.getDurationDays()));
        }
        if(request.getType() != null){
            specification = specification.and(TripSpecifications.hasType(request.getType()));
        }
        if(request.getMinPrice() != null || request.getMaxPrice() != null){
            specification = specification.and(TripSpecifications.priceBetween(
                    request.getMinPrice(),
                    request.getMaxPrice()
            ));
        }
        return specification;
    }

    @Transactional(readOnly = true)
    public TripResponse getFullTripById(Long tripId){
        Trip trip = getTripById(tripId);

        return tripMapper.mapToResponse(trip);
    }

    private Trip getTripById(Long tripId){
        Optional<Trip> optional = tripRepository.findById(tripId);
        if(optional.isEmpty()){
            throw new BadRequestException("trip no found");
        }
        return optional.get();
    }

    @Transactional(readOnly = true)
    public Page<TripCardResponse> getTripsForUser(Integer page, User user){
        int pageNumber = page != null
                ? PageProperties.getPage(page)
                : PageProperties.PAGE_DEFAULT;
        Pageable pageable = PageRequest.of(
                pageNumber,
                PageProperties.PAGE_SIZE,
                Sort.by(
                        Sort.Order.desc(TripFieldsName.DATE_FROM),
                        Sort.Order.desc(TripFieldsName.ID)
                )
        );
        Page<Trip> trips;
        LocalDateTime now = LocalDateTime.now();

        if(user instanceof Guide){
            trips = tripRepository.findAllByGuide(pageable, (Guide) user);
        }else if (user instanceof Traveler){
            trips = tripRepository.findAllByTravelerAndDateFromAfter(pageable, (Traveler) user, now);
        }else {
            throw new UnsupportedUserException(
                    "Unsupported user type: " + user.getClass().getSimpleName());
        }

        return trips.map(tripMapper::mapToCardResponse);
    }
}
