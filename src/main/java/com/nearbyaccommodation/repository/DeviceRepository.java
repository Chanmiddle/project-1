package com.nearbyaccommodation.repository;

import com.nearbyaccommodation.entity.Device;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceRepository extends JpaRepository<Device, Long> {

    List<Device> findByUserUserIdOrderByDeviceNameAsc(Long userId);
}
