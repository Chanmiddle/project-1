package com.nearbyaccommodation.dto;

import java.math.BigDecimal;

/**
 * DTO for driver fare calculation response.
 * Returned by the /api/driver-fare-estimate endpoint.
 */
public record DriverFareEstimate(
        String distanceText,
        Integer distanceMeters,
        String durationText,
        Integer durationSeconds,
        BigDecimal estimatedFareTzs,
        String fareCurrencyCode
) {
}
