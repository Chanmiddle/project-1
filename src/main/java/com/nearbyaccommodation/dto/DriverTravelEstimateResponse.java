package com.nearbyaccommodation.dto;

public record DriverTravelEstimateResponse(
        Long driverId,
        String firstName,
        String lastName,
        String phoneNumber,
        String drivingDistanceText,
        Integer drivingDistanceMeters,
        String travelTimeText,
        Integer travelTimeSeconds,
        Boolean estimateAvailable
) {
}
