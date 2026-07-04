package com.nearbyaccommodation.controller;

import com.nearbyaccommodation.dto.DriverFareEstimate;
import com.nearbyaccommodation.service.DistanceMatrixService;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for driver and transportation-related API endpoints.
 * Handles fare estimation by calculating distance using Google Distance Matrix API.
 *
 * Endpoints:
 * - GET /api/driver-fare-estimate - Calculate expected driver fare and distance
 */
@Validated
@RestController
@RequestMapping("/api")
public class DriverController {

    private final DistanceMatrixService distanceMatrixService;

    public DriverController(DistanceMatrixService distanceMatrixService) {
        this.distanceMatrixService = distanceMatrixService;
    }

    /**
     * Estimate driver fare and travel time for a route.
     *
     * This endpoint is called only when the user explicitly toggles "Need a Driver" ON.
     * It calculates the driving distance and estimated fare from driver location to user location.
     *
     * Query Parameters:
     * - originLat: Driver's current latitude
     * - originLng: Driver's current longitude
     * - destLat: User's destination latitude
     * - destLng: User's destination longitude
     *
     * @param originLat Driver's current latitude (between -90 and 90)
     * @param originLng Driver's current longitude (between -180 and 180)
     * @param destLat User's destination latitude (between -90 and 90)
     * @param destLng User's destination longitude (between -180 and 180)
     * @return DriverFareEstimate containing distance, duration, and fare in TZS
     * @throws GoogleMapsIntegrationException if API call fails
     */
    @GetMapping("/driver-fare-estimate")
    public ResponseEntity<DriverFareEstimate> estimateDriverFare(
            @RequestParam @DecimalMin("-90.0") @DecimalMax("90.0") Double originLat,
            @RequestParam @DecimalMin("-180.0") @DecimalMax("180.0") Double originLng,
            @RequestParam @DecimalMin("-90.0") @DecimalMax("90.0") Double destLat,
            @RequestParam @DecimalMin("-180.0") @DecimalMax("180.0") Double destLng
    ) {
        DistanceMatrixService.DistanceAndFareResult result =
                distanceMatrixService.calculateDistanceAndFare(originLat, originLng, destLat, destLng);

        DriverFareEstimate estimate = new DriverFareEstimate(
                result.getDistanceText(),
                result.getDistanceMeters(),
                result.getDurationText(),
                result.getDurationSeconds(),
                result.getFareTzs(),
                "TZS"
        );

        return ResponseEntity.ok(estimate);
    }
}
