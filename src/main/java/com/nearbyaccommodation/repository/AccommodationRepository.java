package com.nearbyaccommodation.repository;

import com.nearbyaccommodation.entity.Accommodation;
import com.nearbyaccommodation.enums.AccommodationType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AccommodationRepository extends JpaRepository<Accommodation, Long> {

    @Query("""
            SELECT accommodation
            FROM Accommodation accommodation
            WHERE accommodation.active = true
            """)
    List<Accommodation> findAllActiveAccommodations();

    @Query("""
            SELECT accommodation
            FROM Accommodation accommodation
            WHERE accommodation.active = true
            AND accommodation.latitude BETWEEN :minLat AND :maxLat
            AND accommodation.longitude BETWEEN :minLng AND :maxLng
            """)
    List<Accommodation> findActiveInBoundingBox(
            @Param("minLat") java.math.BigDecimal minLat,
            @Param("maxLat") java.math.BigDecimal maxLat,
            @Param("minLng") java.math.BigDecimal minLng,
            @Param("maxLng") java.math.BigDecimal maxLng
    );

    long countByActiveTrue();

    List<Accommodation> findByAccommodationTypeAndVerifiedFalseAndActiveTrueOrderByCreatedAtDesc(AccommodationType accommodationType);

    long countByActiveTrueAndAccommodationTypeIn(Collection<AccommodationType> accommodationTypes);
    
    List<Accommodation> findByVerified(boolean verified);
}
