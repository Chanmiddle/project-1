package com.nearbyaccommodation.controller;

import com.nearbyaccommodation.dto.DriverTrackingRow;
import com.nearbyaccommodation.entity.Driver;
import com.nearbyaccommodation.repository.DriverRepository;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/drivers")
public class DriverPageController {

    private final DriverRepository driverRepository;

    public DriverPageController(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @GetMapping("/tracking")
    public String tracking(Model model) {
        model.addAttribute("drivers", findDriverTrackingRows());
        return "drivers-tracking";
    }

    private List<DriverTrackingRow> findDriverTrackingRows() {
        return driverRepository.findAvailableDriversWithKnownLocation()
                .stream()
                .map(this::toDriverTrackingRow)
                .toList();
    }

    private DriverTrackingRow toDriverTrackingRow(Driver driver) {
        return new DriverTrackingRow(
                driver.getDriverId(),
                driver.getFirstName(),
                driver.getLastName(),
                driver.getPhoneNumber(),
                driver.getEmail(),
                driver.getVehicleType(),
                driver.getVehicleRegistrationNumber(),
                driver.getVehicleCapacity(),
                driver.getCurrentLatitude(),
                driver.getCurrentLongitude(),
                driver.getAvailabilityStatus().name()
        );
    }
}
