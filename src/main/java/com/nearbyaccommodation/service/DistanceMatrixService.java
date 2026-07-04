package com.nearbyaccommodation.service;

import com.nearbyaccommodation.dto.GoogleDistanceMatrixResponse;
import com.nearbyaccommodation.utility.GoogleApiKeyProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class DistanceMatrixService {

    private static final Logger log = LoggerFactory.getLogger(DistanceMatrixService.class);
    private static final double AVERAGE_DRIVING_SPEED_KMH = 40.0;
    private static final double ROAD_DISTANCE_FACTOR = 1.3;

    private final RestTemplate restTemplate;
    private final GoogleApiKeyProvider apiKeyProvider;
    private final BigDecimal baseFareTzs;
    private final BigDecimal perKmFareTzs;
    private final String googleDistanceMatrixUrl = "https://maps.googleapis.com/maps/api/distancematrix/json";

    public DistanceMatrixService(
            RestTemplate restTemplate,
            GoogleApiKeyProvider apiKeyProvider,
            @Value("${transport.fare.base-tzs:3000}") BigDecimal baseFareTzs,
            @Value("${transport.fare.per-km-tzs:1200}") BigDecimal perKmFareTzs) {

        this.restTemplate = restTemplate;
        this.apiKeyProvider = apiKeyProvider;
        this.baseFareTzs = baseFareTzs;
        this.perKmFareTzs = perKmFareTzs;
    }

    public GoogleDistanceMatrixResponse calculateDistance(
            Double originLat,
            Double originLng,
            Double destLat,
            Double destLng) {

        if (!apiKeyProvider.isBackendApiKeyConfigured()) {
            throw new IllegalStateException("Google Maps API key is not configured");
        }

        if (originLat == null || originLng == null || destLat == null || destLng == null) {
            throw new IllegalArgumentException("Invalid coordinates");
        }

        try {
            String url = UriComponentsBuilder.fromHttpUrl(googleDistanceMatrixUrl)
                    .queryParam("origins", originLat + "," + originLng)
                    .queryParam("destinations", destLat + "," + destLng)
                    .queryParam("key", apiKeyProvider.getBackendApiKey())
                    .queryParam("units", "metric")
                    .build()
                    .toUriString();

            GoogleDistanceMatrixResponse response = restTemplate.getForObject(url, GoogleDistanceMatrixResponse.class);

            if (response == null || !"OK".equals(response.status())
                    || response.rows() == null || response.rows().isEmpty()
                    || response.rows().get(0).elements() == null || response.rows().get(0).elements().isEmpty()
                    || !"OK".equals(response.rows().get(0).elements().get(0).status())) {
                throw new RuntimeException("Google API returned non-OK status");
            }

            return response;

        } catch (Exception e) {
            throw new RuntimeException("Google Distance Matrix API call failed: " + e.getMessage(), e);
        }
    }

    public BigDecimal calculateFareTzs(Integer distanceMeters) {
        if (distanceMeters == null || distanceMeters < 0) {
            return baseFareTzs;
        }

        BigDecimal distanceKm = new BigDecimal(distanceMeters).divide(new BigDecimal(1000), 2, RoundingMode.HALF_UP);
        BigDecimal distanceFare = distanceKm.multiply(perKmFareTzs);
        BigDecimal totalFare = baseFareTzs.add(distanceFare);

        return totalFare.setScale(0, RoundingMode.HALF_UP);
    }

    public DistanceAndFareResult calculateDistanceAndFare(
            Double originLat,
            Double originLng,
            Double destLat,
            Double destLng) {

        if (apiKeyProvider.isBackendApiKeyConfigured()) {
            try {
                GoogleDistanceMatrixResponse response = calculateDistance(originLat, originLng, destLat, destLng);
                GoogleDistanceMatrixResponse.Element element = response.rows().get(0).elements().get(0);

                Integer distanceMeters = element.distance().value();
                Integer durationSeconds = element.duration().value();
                BigDecimal fareTzs = calculateFareTzs(distanceMeters);

                return new DistanceAndFareResult(
                        element.distance().text(),
                        distanceMeters,
                        element.duration().text(),
                        durationSeconds,
                        fareTzs
                );
            } catch (Exception e) {
                log.warn("Google Distance Matrix API failed, falling back to estimated distance: {}", e.getMessage());
            }
        } else {
            log.info("Google Maps API key not configured, using estimated distance");
        }

        return estimateDistanceAndFare(originLat, originLng, destLat, destLng);
    }

    private DistanceAndFareResult estimateDistanceAndFare(
            Double originLat, Double originLng, Double destLat, Double destLng) {

        double straightKm = haversineKm(originLat, originLng, destLat, destLng);
        double roadKm = straightKm * ROAD_DISTANCE_FACTOR;
        int distanceMeters = (int) Math.round(roadKm * 1000);

        double durationHours = roadKm / AVERAGE_DRIVING_SPEED_KMH;
        int durationSeconds = (int) Math.round(durationHours * 3600);

        String distanceText = String.format("%.1f km", roadKm);
        String durationText = formatDuration(durationSeconds);

        BigDecimal fareTzs = calculateFareTzs(distanceMeters);

        return new DistanceAndFareResult(distanceText, distanceMeters, durationText, durationSeconds, fareTzs);
    }

    private double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private String formatDuration(int seconds) {
        int hours = seconds / 3600;
        int minutes = (seconds % 3600) / 60;
        if (hours > 0) {
            return hours + "h " + minutes + "min";
        }
        return minutes + " min";
    }

    public static class DistanceAndFareResult {
        public final String distanceText;
        public final Integer distanceMeters;
        public final String durationText;
        public final Integer durationSeconds;
        public final BigDecimal fareTzs;

        public DistanceAndFareResult(
                String distanceText,
                Integer distanceMeters,
                String durationText,
                Integer durationSeconds,
                BigDecimal fareTzs) {
            this.distanceText = distanceText;
            this.distanceMeters = distanceMeters;
            this.durationText = durationText;
            this.durationSeconds = durationSeconds;
            this.fareTzs = fareTzs;
        }

        public String getDistanceText() { return distanceText; }
        public Integer getDistanceMeters() { return distanceMeters; }
        public String getDurationText() { return durationText; }
        public Integer getDurationSeconds() { return durationSeconds; }
        public BigDecimal getFareTzs() { return fareTzs; }
    }
}
