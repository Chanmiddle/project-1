package com.nearbyaccommodation.service;

import com.nearbyaccommodation.dto.AdminBookingLogRow;
import com.nearbyaccommodation.entity.Accommodation;
import com.nearbyaccommodation.entity.Booking;
import com.nearbyaccommodation.enums.AccommodationType;
import com.nearbyaccommodation.enums.BookingStatus;
import com.nearbyaccommodation.enums.DriverAvailabilityStatus;
import com.nearbyaccommodation.enums.PaymentStatus;
import com.nearbyaccommodation.exception.ResourceNotFoundException;
import com.nearbyaccommodation.repository.AccommodationRepository;
import com.nearbyaccommodation.repository.BookingRepository;
import com.nearbyaccommodation.repository.DriverRepository;
import com.nearbyaccommodation.repository.RoomRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminDashboardService {

    private final AccommodationRepository accommodationRepository;
    private final DriverRepository driverRepository;
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    public AdminDashboardService(
            AccommodationRepository accommodationRepository,
            DriverRepository driverRepository,
            BookingRepository bookingRepository,
            RoomRepository roomRepository
    ) {
        this.accommodationRepository = accommodationRepository;
        this.driverRepository = driverRepository;
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional(readOnly = true)
    public long countRegisteredHotels() {
        return accommodationRepository.countByActiveTrueAndAccommodationTypeIn(
                List.of(AccommodationType.HOTEL, AccommodationType.GUEST_HOUSE)
        );
    }

    @Transactional(readOnly = true)
    public long countActiveDrivers() {
        return driverRepository.countByActiveTrueAndAvailabilityStatus(DriverAvailabilityStatus.AVAILABLE);
    }

    @Transactional(readOnly = true)
    public BigDecimal calculateSystemRevenueTzs() {
        return bookingRepository.sumRevenueByPaymentStatuses(List.of(PaymentStatus.PAID, PaymentStatus.PARTIALLY_PAID));
    }

    @Transactional(readOnly = true)
    public List<Accommodation> findPendingGuestHouseApplications() {
        return accommodationRepository.findByAccommodationTypeAndVerifiedFalseAndActiveTrueOrderByCreatedAtDesc(
                AccommodationType.GUEST_HOUSE
        );
    }

    @Transactional(readOnly = true)
    public List<AdminBookingLogRow> findOngoingBookingLogRows() {
        return bookingRepository.findTop50ByBookingStatusInOrderByBookedAtDesc(
                        List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED)
                )
                .stream()
                .map(this::toBookingLogRow)
                .toList();
    }

    @Transactional
    public void approveAccommodation(Long accommodationId) {
        Accommodation accommodation = accommodationRepository.findById(accommodationId)
                .orElseThrow(() -> new ResourceNotFoundException("Accommodation not found with id: " + accommodationId));
        accommodation.setVerified(true);
        accommodation.setActive(true);
        accommodationRepository.save(accommodation);
    }

    @Transactional
    public void rejectAccommodation(Long accommodationId) {
        Accommodation accommodation = accommodationRepository.findById(accommodationId)
                .orElseThrow(() -> new ResourceNotFoundException("Accommodation not found with id: " + accommodationId));
        accommodation.setVerified(false);
        accommodation.setActive(false);
        accommodationRepository.save(accommodation);
    }

    @Transactional(readOnly = true)
    public long countTotalRooms() {
        return roomRepository.count();
    }

    @Transactional(readOnly = true)
    public long countPendingApplications() {
        return accommodationRepository.findByAccommodationTypeAndVerifiedFalseAndActiveTrueOrderByCreatedAtDesc(
                AccommodationType.GUEST_HOUSE
        ).size();
    }

    private AdminBookingLogRow toBookingLogRow(Booking booking) {
        String customerName = booking.getUser().getFirstName() + " " + booking.getUser().getLastName();
        String roomName = booking.getRoom().getRoomName() != null && !booking.getRoom().getRoomName().isBlank()
                ? booking.getRoom().getRoomName()
                : booking.getRoom().getRoomType().name();
        String driverName = booking.getDriver() == null
                ? "Not assigned"
                : booking.getDriver().getFirstName() + " " + booking.getDriver().getLastName();
        return new AdminBookingLogRow(
                booking.getBookingId(),
                customerName,
                booking.getAccommodation().getAccommodationName(),
                roomName,
                driverName,
                booking.getBookingStatus().name(),
                booking.getPaymentStatus().name(),
                booking.getTotalAmountTzs(),
                booking.getBookedAt()
        );
    }
}
