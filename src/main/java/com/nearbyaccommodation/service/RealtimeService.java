package com.nearbyaccommodation.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class RealtimeService {

    private final SimpMessagingTemplate messagingTemplate;

    public RealtimeService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcastNewBooking(Long bookingId, String customerName, String accommodationName,
                                     String roomName, BigDecimal totalAmount, String status) {
        Map<String, Object> payload = Map.of(
                "type", "NEW_BOOKING",
                "bookingId", bookingId,
                "customerName", customerName,
                "accommodationName", accommodationName,
                "roomName", roomName,
                "totalAmount", totalAmount,
                "status", status,
                "timestamp", Instant.now().toString()
        );
        messagingTemplate.convertAndSend("/topic/admin/bookings", payload);
        broadcastMetricsUpdate();
    }

    public void broadcastBookingStatusChange(Long bookingId, String newStatus) {
        Map<String, Object> payload = Map.of(
                "type", "BOOKING_STATUS_CHANGE",
                "bookingId", bookingId,
                "newStatus", newStatus,
                "timestamp", Instant.now().toString()
        );
        messagingTemplate.convertAndSend("/topic/admin/bookings", payload);
        broadcastMetricsUpdate();
    }

    public void broadcastMetricsUpdate() {
        messagingTemplate.convertAndSend("/topic/admin/metrics/refresh", Map.of(
                "type", "REFRESH_METRICS",
                "timestamp", Instant.now().toString()
        ));
    }

    public void broadcastAccommodationUpdate(String action, String accommodationName) {
        Map<String, Object> payload = Map.of(
                "type", "ACCOMMODATION_UPDATE",
                "action", action,
                "accommodationName", accommodationName,
                "timestamp", Instant.now().toString()
        );
        messagingTemplate.convertAndSend("/topic/admin/accommodations", payload);
        broadcastMetricsUpdate();
    }

    public void broadcastVerificationCode(String requestId, String code, String email) {
        Map<String, Object> payload = Map.of(
                "type", "VERIFICATION_CODE",
                "requestId", requestId,
                "code", code,
                "email", email,
                "timestamp", Instant.now().toString()
        );
        messagingTemplate.convertAndSend("/topic/user/verification/" + requestId, payload);
    }
}
