package com.nearbyaccommodation.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nearbyaccommodation.dto.AccommodationNearbyResponse;
import com.nearbyaccommodation.dto.DriverTravelEstimateResponse;
import com.nearbyaccommodation.dto.GoogleDistanceMatrixResponse;
import com.nearbyaccommodation.dto.RoomResponse;
import com.nearbyaccommodation.entity.Accommodation;
import com.nearbyaccommodation.entity.Driver;
import com.nearbyaccommodation.entity.Room;
import com.nearbyaccommodation.exception.GoogleMapsIntegrationException;
import com.nearbyaccommodation.exception.ResourceNotFoundException;
import com.nearbyaccommodation.repository.AccommodationRepository;
import com.nearbyaccommodation.repository.DriverRepository;
import com.nearbyaccommodation.repository.RoomRepository;
import com.nearbyaccommodation.utility.GoogleApiKeyProvider;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@Transactional(readOnly = true)
public class AccommodationService {

    private static final double EARTH_RADIUS_KM = 6371.0088;

    private final AccommodationRepository accommodationRepository;
    private final RoomRepository roomRepository;
    private final DriverRepository driverRepository;
    private final RestClient restClient;
    private final GoogleApiKeyProvider apiKeyProvider;
    private final ObjectMapper objectMapper;

    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() {};

    public AccommodationService(
            AccommodationRepository accommodationRepository,
            RoomRepository roomRepository,
            DriverRepository driverRepository,
            RestClient.Builder restClientBuilder,
            GoogleApiKeyProvider apiKeyProvider,
            ObjectMapper objectMapper
    ) {
        this.accommodationRepository = accommodationRepository;
        this.roomRepository = roomRepository;
        this.driverRepository = driverRepository;
        this.restClient = restClientBuilder.build();
        this.apiKeyProvider = apiKeyProvider;
        this.objectMapper = objectMapper;
    }

    public List<AccommodationNearbyResponse> findNearbyAccommodations(
            double userLatitude,
            double userLongitude,
            double radiusKm,
            int limit,
            String query,
            String type,
            String sortBy
    ) {
        DriverTravelEstimateResponse nearestDriverEstimate = findNearestAvailableDriverEstimate(userLatitude, userLongitude)
                .orElse(null);

        double latDelta = Math.toDegrees(radiusKm / EARTH_RADIUS_KM);
        double lngDelta = Math.toDegrees(radiusKm / EARTH_RADIUS_KM / Math.cos(Math.toRadians(userLatitude)));

        BigDecimal minLat = BigDecimal.valueOf(userLatitude - latDelta);
        BigDecimal maxLat = BigDecimal.valueOf(userLatitude + latDelta);
        BigDecimal minLng = BigDecimal.valueOf(userLongitude - lngDelta);
        BigDecimal maxLng = BigDecimal.valueOf(userLongitude + lngDelta);

        var stream = accommodationRepository.findActiveInBoundingBox(minLat, maxLat, minLng, maxLng)
                .stream()
                .map(accommodation -> mapAccommodationWithDistance(accommodation, userLatitude, userLongitude, nearestDriverEstimate))
                .filter(response -> response.distanceKm().compareTo(BigDecimal.valueOf(radiusKm)) <= 0);

        if (query != null && !query.isBlank()) {
            String q = query.trim().toLowerCase();
            stream = stream.filter(a ->
                    a.accommodationName().toLowerCase().contains(q) ||
                    (a.description() != null && a.description().toLowerCase().contains(q)) ||
                    (a.region() != null && a.region().toLowerCase().contains(q)) ||
                    (a.district() != null && a.district().toLowerCase().contains(q))
            );
        }

        if (type != null && !type.isBlank()) {
            String t = type.trim().toUpperCase();
            stream = stream.filter(a -> a.accommodationType().equals(t));
        }

        if ("name".equalsIgnoreCase(sortBy)) {
            stream = stream.sorted(Comparator.comparing(AccommodationNearbyResponse::accommodationName));
        } else {
            stream = stream.sorted(Comparator.comparing(AccommodationNearbyResponse::distanceKm));
        }

        return stream.limit(limit).toList();
    }

    public List<RoomResponse> getRoomsForAccommodation(Long accommodationId) {
        if (!accommodationRepository.existsById(accommodationId)) {
            throw new ResourceNotFoundException("Accommodation not found with id: " + accommodationId);
        }

        return roomRepository.findByAccommodationAccommodationIdOrderByPriceTzsAsc(accommodationId)
                .stream()
                .map(this::mapRoom)
                .toList();
    }

    private AccommodationNearbyResponse mapAccommodationWithDistance(
            Accommodation accommodation,
            double userLatitude,
            double userLongitude,
            DriverTravelEstimateResponse nearestDriverEstimate
    ) {
        double distanceKm = calculateHaversineDistanceKm(
                userLatitude,
                userLongitude,
                accommodation.getLatitude().doubleValue(),
                accommodation.getLongitude().doubleValue()
        );

        return new AccommodationNearbyResponse(
                accommodation.getAccommodationId(),
                accommodation.getAccommodationName(),
                accommodation.getAccommodationType().name(),
                accommodation.getDescription(),
                accommodation.getRegion(),
                accommodation.getDistrict(),
                accommodation.getWard(),
                accommodation.getStreetAddress(),
                accommodation.getLatitude(),
                accommodation.getLongitude(),
                BigDecimal.valueOf(distanceKm).setScale(2, RoundingMode.HALF_UP),
                accommodation.getContactPhone(),
                accommodation.getContactEmail(),
                accommodation.getPhotoUrl(),
                parseJsonList(accommodation.getGalleryPhotos()),
                parseJsonList(accommodation.getAmenities()),
                accommodation.getCancellationPolicy(),
                nearestDriverEstimate
        );
    }

    private List<String> parseJsonList(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, STRING_LIST_TYPE);
        } catch (Exception e) {
            return List.of();
        }
    }

    private RoomResponse mapRoom(Room room) {
        return new RoomResponse(
                room.getRoomId(),
                room.getRoomType().name(),
                room.getRoomName(),
                room.getDescription(),
                room.getCapacityAdults(),
                room.getCapacityChildren(),
                room.getPriceTzs(),
                room.getAvailabilityStatus().name(),
                room.getTotalUnits(),
                room.getAvailableUnits()
        );
    }

    private Optional<DriverTravelEstimateResponse> findNearestAvailableDriverEstimate(
            double userLatitude,
            double userLongitude
    ) {
        Optional<Driver> nearestDriver = driverRepository.findAvailableDriversWithKnownLocation()
                .stream()
                .min(Comparator.comparing(driver -> calculateHaversineDistanceKm(
                        userLatitude,
                        userLongitude,
                        driver.getCurrentLatitude().doubleValue(),
                        driver.getCurrentLongitude().doubleValue()
                )));

        return nearestDriver.map(driver -> calculateDriverTravelEstimate(driver, userLatitude, userLongitude));
    }

    private DriverTravelEstimateResponse calculateDriverTravelEstimate(
            Driver driver,
            double userLatitude,
            double userLongitude
    ) {
        if (!apiKeyProvider.isBackendApiKeyConfigured()) {
            return unavailableDriverEstimate(driver);
        }

        URI uri = UriComponentsBuilder
                .fromUriString("https://maps.googleapis.com/maps/api/distancematrix/json")
                .queryParam("origins", driver.getCurrentLatitude() + "," + driver.getCurrentLongitude())
                .queryParam("destinations", userLatitude + "," + userLongitude)
                .queryParam("mode", "driving")
                .queryParam("units", "metric")
                .queryParam("key", apiKeyProvider.getBackendApiKey())
                .build()
                .toUri();

        GoogleDistanceMatrixResponse response;
        try {
            response = restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(GoogleDistanceMatrixResponse.class);
        } catch (RuntimeException exception) {
            throw new GoogleMapsIntegrationException("Failed to call Google Maps Distance Matrix API", exception);
        }

        if (response == null || response.rows() == null || response.rows().isEmpty()) {
            return unavailableDriverEstimate(driver);
        }

        GoogleDistanceMatrixResponse.Row row = response.rows().get(0);

        if (row.elements() == null || row.elements().isEmpty()) {
            return unavailableDriverEstimate(driver);
        }

        GoogleDistanceMatrixResponse.Element element = row.elements().get(0);

        if (!"OK".equalsIgnoreCase(element.status()) || element.distance() == null || element.duration() == null) {
            return unavailableDriverEstimate(driver);
        }

        return new DriverTravelEstimateResponse(
                driver.getDriverId(),
                driver.getFirstName(),
                driver.getLastName(),
                driver.getPhoneNumber(),
                element.distance().text(),
                element.distance().value(),
                element.duration().text(),
                element.duration().value(),
                true
        );
    }

    private DriverTravelEstimateResponse unavailableDriverEstimate(Driver driver) {
        return new DriverTravelEstimateResponse(
                driver.getDriverId(),
                driver.getFirstName(),
                driver.getLastName(),
                driver.getPhoneNumber(),
                null,
                null,
                null,
                null,
                false
        );
    }

    private double calculateHaversineDistanceKm(
            double latitudeOne,
            double longitudeOne,
            double latitudeTwo,
            double longitudeTwo
    ) {
        double latitudeDistance = Math.toRadians(latitudeTwo - latitudeOne);
        double longitudeDistance = Math.toRadians(longitudeTwo - longitudeOne);
        double startLatitude = Math.toRadians(latitudeOne);
        double endLatitude = Math.toRadians(latitudeTwo);
        double haversine = Math.sin(latitudeDistance / 2) * Math.sin(latitudeDistance / 2)
                + Math.cos(startLatitude) * Math.cos(endLatitude)
                * Math.sin(longitudeDistance / 2) * Math.sin(longitudeDistance / 2);
        double angularDistance = 2 * Math.atan2(Math.sqrt(haversine), Math.sqrt(1 - haversine));
        return EARTH_RADIUS_KM * angularDistance;
    }
}
