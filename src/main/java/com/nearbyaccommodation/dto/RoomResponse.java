package com.nearbyaccommodation.dto;

import java.math.BigDecimal;

public record RoomResponse(
        Long roomId,
        String roomType,
        String roomName,
        String description,
        Integer capacityAdults,
        Integer capacityChildren,
        BigDecimal priceTzs,
        String availabilityStatus,
        Integer totalUnits,
        Integer availableUnits
) {
}
