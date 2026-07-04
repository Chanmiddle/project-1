package com.nearbyaccommodation.controller;

import com.nearbyaccommodation.dto.AuthenticatedUser;
import com.nearbyaccommodation.dto.BookingRequest;
import com.nearbyaccommodation.entity.Booking;
import com.nearbyaccommodation.repository.BookingRepository;
import com.nearbyaccommodation.security.AuthContextResolver;
import com.nearbyaccommodation.service.BookingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingRestController {

    private final BookingService bookingService;
    private final BookingRepository bookingRepository;
    private final AuthContextResolver authContextResolver;

    public BookingRestController(
            BookingService bookingService,
            BookingRepository bookingRepository,
            AuthContextResolver authContextResolver
    ) {
        this.bookingService = bookingService;
        this.bookingRepository = bookingRepository;
        this.authContextResolver = authContextResolver;
    }

    @PostMapping
    public ResponseEntity<?> createBooking(
            @Valid @RequestBody BookingRequest request,
            HttpServletRequest httpRequest
    ) {
        AuthenticatedUser user = authContextResolver.resolve(httpRequest)
                .orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Authentication required"));
        }

        try {
            Booking booking = bookingService.createBooking(request, user.userId());
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "bookingId", booking.getBookingId(),
                    "status", booking.getBookingStatus().name(),
                    "totalAmountTzs", booking.getTotalAmountTzs(),
                    "message", "Booking created successfully"
            ));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
        }
    }

    @GetMapping("/user/me")
    public ResponseEntity<?> getUserBookings(HttpServletRequest httpRequest) {
        AuthenticatedUser user = authContextResolver.resolve(httpRequest)
                .orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Authentication required"));
        }

        List<Booking> bookings = bookingRepository.findTop10ByUserUserIdOrderByBookedAtDesc(user.userId());
        List<Map<String, Object>> result = bookings.stream().map(b -> Map.<String, Object>of(
                "bookingId", b.getBookingId(),
                "accommodationName", b.getAccommodation().getAccommodationName(),
                "roomName", b.getRoom().getRoomName() != null ? b.getRoom().getRoomName() : b.getRoom().getRoomType().name(),
                "checkInDate", b.getCheckInDate().toString(),
                "checkOutDate", b.getCheckOutDate().toString(),
                "status", b.getBookingStatus().name(),
                "totalAmountTzs", b.getTotalAmountTzs(),
                "bookedAt", b.getBookedAt().toString()
        )).toList();

        return ResponseEntity.ok(result);
    }
}
