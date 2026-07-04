package com.nearbyaccommodation.dto;

import java.math.BigDecimal;
import java.util.List;

public record AccommodationNearbyResponse(
        Long accommodationId,
        String accommodationName,
        String accommodationType,
        String description,
        String region,
        String district,
        String ward,
        String streetAddress,
        BigDecimal latitude,
        BigDecimal longitude,
        BigDecimal distanceKm,
        String contactPhone,
        String contactEmail,
        String photoUrl,
        List<String> galleryPhotos,
        List<String> amenities,
        String cancellationPolicy,
        DriverTravelEstimateResponse nearestAvailableDriver
) {
}
