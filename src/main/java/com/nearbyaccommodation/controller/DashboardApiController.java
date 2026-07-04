package com.nearbyaccommodation.controller;

import com.nearbyaccommodation.dto.AuthenticatedUser;
import com.nearbyaccommodation.security.AuthContextResolver;
import com.nearbyaccommodation.service.DashboardApiService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class DashboardApiController {

    private final DashboardApiService dashboardApiService;
    private final AuthContextResolver authContextResolver;

    public DashboardApiController(DashboardApiService dashboardApiService, AuthContextResolver authContextResolver) {
        this.dashboardApiService = dashboardApiService;
        this.authContextResolver = authContextResolver;
    }

    @GetMapping("/api/devices")
    public ResponseEntity<?> devices(HttpServletRequest request) {
        AuthenticatedUser user = requireUser(request);
        return ResponseEntity.ok(dashboardApiService.findDevices(user));
    }

    @GetMapping("/api/rooms")
    public ResponseEntity<?> rooms(HttpServletRequest request) {
        AuthenticatedUser user = requireUser(request);
        return ResponseEntity.ok(Map.of("rooms", dashboardApiService.findRooms(user)));
    }

    @GetMapping("/api/snapshots")
    public ResponseEntity<?> snapshots(HttpServletRequest request) {
        AuthenticatedUser user = requireUser(request);
        return ResponseEntity.ok(Map.of("snapshots", dashboardApiService.findSnapshotTimeline(user)));
    }

    @GetMapping("/api/reports")
    public ResponseEntity<?> reports(HttpServletRequest request) {
        AuthenticatedUser user = requireUser(request);
        return ResponseEntity.ok(dashboardApiService.buildReports(user));
    }

    @GetMapping("/api/support/tickets")
    public ResponseEntity<?> supportTickets(HttpServletRequest request) {
        AuthenticatedUser user = requireUser(request);
        if (!user.isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }
        return ResponseEntity.ok(Map.of("tickets", dashboardApiService.findSupportTickets(user)));
    }

    @GetMapping("/api/map-coordinates")
    public ResponseEntity<?> mapCoordinates(HttpServletRequest request) {
        AuthenticatedUser user = requireUser(request);
        return ResponseEntity.ok(Map.of("devices", dashboardApiService.findMapCoordinates(user)));
    }

    @GetMapping("/api/map/full")
    public ResponseEntity<?> fullMapData(HttpServletRequest request) {
        AuthenticatedUser user = requireUser(request);
        return ResponseEntity.ok(dashboardApiService.findAllMapData(user));
    }

    private AuthenticatedUser requireUser(HttpServletRequest request) {
        return authContextResolver.resolve(request)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication Required"));
    }
}
