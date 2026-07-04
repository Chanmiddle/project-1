package com.nearbyaccommodation.service;

import com.nearbyaccommodation.dto.BookingRequest;
import com.nearbyaccommodation.entity.Booking;
import com.nearbyaccommodation.entity.Driver;
import com.nearbyaccommodation.entity.Room;
import com.nearbyaccommodation.entity.User;
import com.nearbyaccommodation.enums.BookingStatus;
import com.nearbyaccommodation.enums.PaymentStatus;
import com.nearbyaccommodation.exception.ResourceNotFoundException;
import com.nearbyaccommodation.repository.BookingRepository;
import com.nearbyaccommodation.repository.DriverRepository;
import com.nearbyaccommodation.repository.RoomRepository;
import com.nearbyaccommodation.repository.UserRepository;
import com.nearbyaccommodation.enums.RoomAvailabilityStatus;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nearbyaccommodation.dto.AdminBookingLogRow;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    private final RealtimeService realtimeService;

    public BookingService(
            BookingRepository bookingRepository,
            RoomRepository roomRepository,
            UserRepository userRepository,
            DriverRepository driverRepository,
            RealtimeService realtimeService
    ) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
        this.driverRepository = driverRepository;
        this.realtimeService = realtimeService;
    }

    @Transactional
    public Booking createBooking(BookingRequest request, Long userId) {
        if (!request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            throw new IllegalArgumentException("Check-out date must be after check-in date");
        }

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + request.getRoomId()));

        if (room.getAvailableUnits() < request.getNumberOfRooms()) {
            throw new IllegalArgumentException("Insufficient available units. Requested: " + request.getNumberOfRooms()
                    + ", available: " + room.getAvailableUnits());
        }
        if (room.getAvailabilityStatus() != RoomAvailabilityStatus.AVAILABLE) {
            throw new IllegalArgumentException("Room is not available for booking (status: " + room.getAvailabilityStatus() + ")");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Driver driver = null;
        if (request.isTransportRequired() && request.getPickupLatitude() != null && request.getPickupLongitude() != null) {
            driver = driverRepository.findAvailableDriversWithKnownLocation()
                    .stream()
                    .min(Comparator.comparing(candidate -> distanceSquared(
                            request.getPickupLatitude(),
                            request.getPickupLongitude(),
                            candidate
                    )))
                    .orElse(null);
        }

        long nights = ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate());
        BigDecimal roomTotal = room.getPriceTzs()
                .multiply(BigDecimal.valueOf(request.getNumberOfRooms()))
                .multiply(BigDecimal.valueOf(nights));
        BigDecimal transportFare = request.isTransportRequired() && request.getTransportFareTzs() != null
                ? request.getTransportFareTzs()
                : BigDecimal.ZERO;

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setAccommodation(room.getAccommodation());
        booking.setRoom(room);
        booking.setDriver(driver);
        booking.setCheckInDate(request.getCheckInDate());
        booking.setCheckOutDate(request.getCheckOutDate());
        booking.setNumberOfAdults(request.getNumberOfAdults());
        booking.setNumberOfChildren(request.getNumberOfChildren());
        booking.setNumberOfRooms(request.getNumberOfRooms());
        booking.setPricePerRoomTzs(room.getPriceTzs());
        booking.setTotalAmountTzs(roomTotal.add(transportFare).setScale(2, RoundingMode.HALF_UP));
        booking.setBookingStatus(BookingStatus.PENDING);
        booking.setPaymentStatus(PaymentStatus.UNPAID);
        booking.setTransportRequired(request.isTransportRequired());
        booking.setPickupLatitude(request.getPickupLatitude());
        booking.setPickupLongitude(request.getPickupLongitude());
        booking.setPickupLocation(request.getPickupLocation());
        booking.setSpecialRequests(request.getSpecialRequests());

        room.setAvailableUnits(room.getAvailableUnits() - request.getNumberOfRooms());
        if (room.getAvailableUnits() <= 0) {
            room.setAvailabilityStatus(RoomAvailabilityStatus.BOOKED);
        }
        roomRepository.save(room);

        Booking saved = bookingRepository.save(booking);

        String customerName = user.getFirstName() + " " + user.getLastName();
        String roomName = room.getRoomName() != null && !room.getRoomName().isBlank()
                ? room.getRoomName() : room.getRoomType().name();
        realtimeService.broadcastNewBooking(
                saved.getBookingId(), customerName,
                room.getAccommodation().getAccommodationName(),
                roomName, saved.getTotalAmountTzs(),
                saved.getBookingStatus().name()
        );

        return saved;
    }

    private BigDecimal distanceSquared(BigDecimal pickupLatitude, BigDecimal pickupLongitude, Driver driver) {
        BigDecimal latitudeDifference = pickupLatitude.subtract(driver.getCurrentLatitude());
        BigDecimal longitudeDifference = pickupLongitude.subtract(driver.getCurrentLongitude());
        return latitudeDifference.multiply(latitudeDifference).add(longitudeDifference.multiply(longitudeDifference));
    }
}
