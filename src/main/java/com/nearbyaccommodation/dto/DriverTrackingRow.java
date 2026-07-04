package com.nearbyaccommodation.dto;

import java.math.BigDecimal;

public record DriverTrackingRow(
        Long driverId,
        String firstName,
        String lastName,
        String phoneNumber,
        String email,
        String vehicleType,
        String vehicleRegistrationNumber,
        Integer vehicleCapacity,
        BigDecimal currentLatitude,
        BigDecimal currentLongitude,
        String availabilityStatus
) {
}
