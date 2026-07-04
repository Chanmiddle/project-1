package com.nearbyaccommodation.controller;

import com.nearbyaccommodation.dto.AccommodationNearbyResponse;
import com.nearbyaccommodation.dto.RoomResponse;
import com.nearbyaccommodation.service.AccommodationService;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/accommodations")
public class AccommodationController {

    private final AccommodationService accommodationService;

    public AccommodationController(AccommodationService accommodationService) {
        this.accommodationService = accommodationService;
    }

    @GetMapping("/nearby")
    public List<AccommodationNearbyResponse> getNearbyAccommodations(
            @RequestParam @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
            @RequestParam @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude,
            @RequestParam(defaultValue = "20") @DecimalMin("0.1") @DecimalMax("200.0") Double radiusKm,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) Integer limit,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "distance") String sortBy
    ) {
        return accommodationService.findNearbyAccommodations(latitude, longitude, radiusKm, limit, query, type, sortBy);
    }

    @GetMapping("/{id}/rooms")
    public List<RoomResponse> getAccommodationRooms(@PathVariable Long id) {
        return accommodationService.getRoomsForAccommodation(id);
    }
}
