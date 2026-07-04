package com.nearbyaccommodation.repository;

import com.nearbyaccommodation.entity.Booking;
import com.nearbyaccommodation.enums.BookingStatus;
import com.nearbyaccommodation.enums.PaymentStatus;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("""
            SELECT COALESCE(SUM(booking.totalAmountTzs), 0)
            FROM Booking booking
            WHERE booking.paymentStatus IN :paymentStatuses
            """)
    BigDecimal sumRevenueByPaymentStatuses(Collection<PaymentStatus> paymentStatuses);

    @EntityGraph(attributePaths = {"user", "accommodation", "room", "driver"})
    List<Booking> findTop50ByBookingStatusInOrderByBookedAtDesc(Collection<BookingStatus> bookingStatuses);

    long countByUserUserId(Long userId);

    long countByUserUserIdAndTransportRequiredTrue(Long userId);

    long countByUserUserIdAndDriverIsNotNull(Long userId);

    long countByUserUserIdAndBookingStatusIn(Long userId, Collection<BookingStatus> bookingStatuses);

    @EntityGraph(attributePaths = {"user", "accommodation", "driver"})
    List<Booking> findTop10ByUserUserIdOrderByBookedAtDesc(Long userId);

    @Query("""
            SELECT COALESCE(SUM(booking.totalAmountTzs), 0)
            FROM Booking booking
            WHERE booking.user.userId = :userId
            """)
    BigDecimal sumTotalAmountByUserId(@Param("userId") Long userId);
}
