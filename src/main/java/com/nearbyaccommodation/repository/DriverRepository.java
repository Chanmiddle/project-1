package com.nearbyaccommodation.repository;

import com.nearbyaccommodation.entity.Driver;
import com.nearbyaccommodation.enums.DriverAvailabilityStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverRepository extends JpaRepository<Driver, Long> {

    List<Driver> findByActiveTrueAndAvailabilityStatusAndCurrentLatitudeIsNotNullAndCurrentLongitudeIsNotNull(
            DriverAvailabilityStatus availabilityStatus
    );

    default List<Driver> findAvailableDriversWithKnownLocation() {
        return findByActiveTrueAndAvailabilityStatusAndCurrentLatitudeIsNotNullAndCurrentLongitudeIsNotNull(
                DriverAvailabilityStatus.AVAILABLE
        );
    }

    long countByActiveTrueAndAvailabilityStatus(DriverAvailabilityStatus availabilityStatus);
}
