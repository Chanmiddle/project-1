package com.nearbyaccommodation.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record AdminBookingLogRow(
        Long bookingId,
        String customerName,
        String accommodationName,
        String roomName,
        String assignedDriverName,
        String bookingStatus,
        String paymentStatus,
        BigDecimal totalAmountTzs,
        Instant bookedAt
) {
}
