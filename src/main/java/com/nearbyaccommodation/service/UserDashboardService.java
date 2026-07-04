package com.nearbyaccommodation.service;

import com.nearbyaccommodation.dto.AuthenticatedUser;
import com.nearbyaccommodation.dto.UserDashboardResponse;
import com.nearbyaccommodation.entity.Booking;
import com.nearbyaccommodation.entity.User;
import com.nearbyaccommodation.enums.BookingStatus;
import com.nearbyaccommodation.exception.ResourceNotFoundException;
import com.nearbyaccommodation.repository.BookingRepository;
import com.nearbyaccommodation.repository.UserRepository;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserDashboardService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    public UserDashboardService(UserRepository userRepository, BookingRepository bookingRepository) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public UserDashboardResponse findDashboardForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        UserDashboardResponse.UserDashboardMetrics metrics = new UserDashboardResponse.UserDashboardMetrics(
                bookingRepository.countByUserUserId(userId),
                bookingRepository.countByUserUserIdAndTransportRequiredTrue(userId),
                bookingRepository.countByUserUserIdAndDriverIsNotNull(userId),
                bookingRepository.countByUserUserIdAndBookingStatusIn(userId, List.of(BookingStatus.PENDING))
        );

        AtomicLong rowNumber = new AtomicLong(1);
        List<UserDashboardResponse.UserDashboardSiteRow> rows = bookingRepository.findTop10ByUserUserIdOrderByBookedAtDesc(userId)
                .stream()
                .map(booking -> toSiteRow(rowNumber.getAndIncrement(), booking))
                .toList();

        return new UserDashboardResponse(toAuthenticatedUser(user), metrics, rows);
    }

    public AuthenticatedUser toAuthenticatedUser(User user) {
        return new AuthenticatedUser(
                user.getUserId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getUserType()
        );
    }

    private UserDashboardResponse.UserDashboardSiteRow toSiteRow(long rowNumber, Booking booking) {
        String website = booking.getAccommodation().getAccommodationName();
        String user = booking.getUser().getFirstName() + " " + booking.getUser().getLastName();
        return new UserDashboardResponse.UserDashboardSiteRow(
                rowNumber,
                website,
                booking.getBookingStatus().name(),
                user,
                booking.getTotalAmountTzs()
        );
    }
}
