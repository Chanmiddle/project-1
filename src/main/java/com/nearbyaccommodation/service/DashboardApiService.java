package com.nearbyaccommodation.service;

import com.nearbyaccommodation.dto.AuthenticatedUser;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class DashboardApiService {

    private final JdbcTemplate jdbcTemplate;

    public DashboardApiService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> findDevices(AuthenticatedUser user) {
        if (user.isAdmin()) {
            return jdbcTemplate.queryForList("""
                    SELECT *
                    FROM devices
                    ORDER BY device_name ASC
                    """);
        }

        return jdbcTemplate.queryForList("""
                SELECT *
                FROM devices
                WHERE user_id = ?
                ORDER BY device_name ASC
                """, user.userId());
    }

    public List<Map<String, Object>> findRooms(AuthenticatedUser user) {
        List<Map<String, Object>> rows;
        try {
            if (user.isAdmin()) {
                rows = jdbcTemplate.queryForList("""
                        SELECT id, device_name, status, latitude, longitude, room_name, user_id
                        FROM devices
                        ORDER BY room_name ASC, device_name ASC
                        """);
            } else {
                rows = jdbcTemplate.queryForList("""
                        SELECT id, device_name, status, latitude, longitude, room_name, user_id
                        FROM devices
                        WHERE user_id = ?
                        ORDER BY room_name ASC, device_name ASC
                        """, user.userId());
            }
        } catch (DataAccessException exception) {
            if (user.isAdmin()) {
                rows = jdbcTemplate.queryForList("""
                        SELECT id, device_name, status, latitude, longitude, 'Unassigned Room' AS room_name, user_id
                        FROM devices
                        ORDER BY device_name ASC
                        """);
            } else {
                rows = jdbcTemplate.queryForList("""
                        SELECT id, device_name, status, latitude, longitude, 'Unassigned Room' AS room_name, user_id
                        FROM devices
                        WHERE user_id = ?
                        ORDER BY device_name ASC
                        """, user.userId());
            }
        }

        Map<String, RoomGroup> groups = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String roomName = normalizeRoomName(row.get("room_name"));
            RoomGroup group = groups.computeIfAbsent(roomName, RoomGroup::new);
            group.add(row);
        }

        return groups.values().stream().map(RoomGroup::toMap).toList();
    }

    public List<Map<String, Object>> findSnapshotTimeline(AuthenticatedUser user) {
        List<Map<String, Object>> rows;
        try {
            if (user.isAdmin()) {
                rows = jdbcTemplate.queryForList("""
                        SELECT s.id AS snapshot_id,
                               s.file_path,
                               s.captured_at,
                               d.id AS device_id,
                               d.device_name,
                               d.room_name,
                               d.status,
                               d.user_id
                        FROM snapshots s
                        JOIN devices d ON d.id = s.device_id
                        ORDER BY s.captured_at DESC
                        """);
            } else {
                rows = jdbcTemplate.queryForList("""
                    SELECT s.id AS snapshot_id,
                           s.file_path,
                           s.captured_at,
                           d.id AS device_id,
                           d.device_name,
                           d.room_name,
                           d.status,
                           d.user_id
                    FROM snapshots s
                    JOIN devices d ON d.id = s.device_id
                    WHERE d.user_id = ?
                    ORDER BY s.captured_at DESC
                    """, user.userId());
            }
        } catch (DataAccessException exception) {
            if (user.isAdmin()) {
                rows = jdbcTemplate.queryForList("""
                        SELECT s.id AS snapshot_id,
                               s.file_path,
                               s.captured_at,
                               d.id AS device_id,
                               d.device_name,
                               'Unassigned Room' AS room_name,
                               d.status,
                               d.user_id
                        FROM snapshots s
                        JOIN devices d ON d.id = s.device_id
                        ORDER BY s.captured_at DESC
                        """);
            } else {
                rows = jdbcTemplate.queryForList("""
                    SELECT s.id AS snapshot_id,
                           s.file_path,
                           s.captured_at,
                           d.id AS device_id,
                           d.device_name,
                           'Unassigned Room' AS room_name,
                           d.status,
                           d.user_id
                    FROM snapshots s
                    JOIN devices d ON d.id = s.device_id
                    WHERE d.user_id = ?
                    ORDER BY s.captured_at DESC
                    """, user.userId());
            }
        }

        return rows.stream().map(row -> {
            Map<String, Object> snapshot = new LinkedHashMap<>(row);
            String filePath = String.valueOf(row.getOrDefault("file_path", ""));
            snapshot.put("snapshot_url", resolveSnapshotUrl(filePath));
            snapshot.put("room_name", normalizeRoomName(row.get("room_name")));
            return snapshot;
        }).toList();
    }

    public Map<String, Object> buildReports(AuthenticatedUser user) {
        List<Map<String, Object>> devicesByStatus;
        Long totalDevices;
        Long totalSnapshots;

        if (user.isAdmin()) {
            devicesByStatus = jdbcTemplate.queryForList("""
                    SELECT status, COUNT(*) AS total
                    FROM devices
                    GROUP BY status
                    ORDER BY status ASC
                    """);
            totalDevices = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM devices", Long.class);
            totalSnapshots = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM snapshots", Long.class);
        } else {
            devicesByStatus = jdbcTemplate.queryForList("""
                    SELECT status, COUNT(*) AS total
                    FROM devices
                    WHERE user_id = ?
                    GROUP BY status
                    ORDER BY status ASC
                    """, user.userId());
            totalDevices = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM devices WHERE user_id = ?", Long.class, user.userId());
            totalSnapshots = jdbcTemplate.queryForObject("""
                    SELECT COUNT(*)
                    FROM snapshots s
                    JOIN devices d ON d.id = s.device_id
                    WHERE d.user_id = ?
                    """, Long.class, user.userId());
        }

        List<Map<String, Object>> requestsTrending;
        List<Map<String, Object>> feedback;

        if (user.isAdmin()) {
            requestsTrending = jdbcTemplate.queryForList("""
                    SELECT DATE(booked_at) AS request_date, COUNT(*) AS total
                    FROM bookings
                    GROUP BY DATE(booked_at)
                    ORDER BY request_date ASC
                    """);
            feedback = queryOptional("""
                        SELECT f.id,
                               f.rating,
                               f.message,
                               f.category,
                               f.created_at,
                               CONCAT(u.first_name, ' ', u.last_name) AS user_name
                        FROM user_feedback f
                        LEFT JOIN users u ON u.user_id = f.user_id
                        ORDER BY f.created_at DESC
                        LIMIT 25
                    """);
        } else {
            requestsTrending = jdbcTemplate.queryForList("""
                    SELECT DATE(booked_at) AS request_date, COUNT(*) AS total
                    FROM bookings
                    WHERE user_id = ?
                    GROUP BY DATE(booked_at)
                    ORDER BY request_date ASC
                    """, user.userId());
            feedback = queryOptional("""
                        SELECT id, rating, message, category, created_at, 'You' AS user_name
                        FROM user_feedback
                        WHERE user_id = ?
                        ORDER BY created_at DESC
                        LIMIT 25
                    """, user.userId());
        }

        return Map.of(
                "totalDevices", totalDevices == null ? 0L : totalDevices,
                "totalSnapshots", totalSnapshots == null ? 0L : totalSnapshots,
                "devicesByStatus", devicesByStatus,
                "requestsTrending", requestsTrending,
                "feedback", feedback
        );
    }

    public List<Map<String, Object>> findSupportTickets(AuthenticatedUser user) {
        if (user.isAdmin()) {
            return queryOptional("""
                    SELECT t.id,
                           t.subject,
                           t.status,
                           t.priority,
                           t.created_at,
                           CONCAT(u.first_name, ' ', u.last_name) AS requester_name,
                           u.email AS requester_email
                    FROM support_tickets t
                    LEFT JOIN users u ON u.user_id = t.user_id
                    ORDER BY t.created_at DESC
                    """);
        }

        return queryOptional("""
                SELECT id, subject, status, priority, created_at
                FROM support_tickets
                WHERE user_id = ?
                ORDER BY created_at DESC
                """, user.userId());
    }

    public Map<String, Object> findAllMapData(AuthenticatedUser user) {
        List<Map<String, Object>> accommodations;
        List<Map<String, Object>> drivers;
        List<Map<String, Object>> devices;

        if (user.isAdmin()) {
            accommodations = jdbcTemplate.queryForList("""
                    SELECT accommodation_id, accommodation_name, accommodation_type, latitude, longitude,
                           street_address, district, region, contact_phone, is_verified, is_active
                    FROM accommodations
                    WHERE latitude IS NOT NULL AND longitude IS NOT NULL AND is_active = true
                    ORDER BY accommodation_name ASC
                    """);
            drivers = jdbcTemplate.queryForList("""
                    SELECT driver_id, first_name, last_name, phone_number, vehicle_type,
                           vehicle_registration_number, vehicle_capacity, current_latitude, current_longitude,
                           availability_status
                    FROM drivers
                    WHERE current_latitude IS NOT NULL AND current_longitude IS NOT NULL AND is_active = true
                    ORDER BY first_name ASC
                    """);
            devices = jdbcTemplate.queryForList("""
                    SELECT id, device_name, status, latitude, longitude
                    FROM devices
                    WHERE latitude IS NOT NULL AND longitude IS NOT NULL
                    ORDER BY device_name ASC
                    """);
        } else {
            accommodations = jdbcTemplate.queryForList("""
                    SELECT accommodation_id, accommodation_name, accommodation_type, latitude, longitude,
                           street_address, district, region, contact_phone, is_verified, is_active
                    FROM accommodations
                    WHERE latitude IS NOT NULL AND longitude IS NOT NULL AND is_active = true
                    ORDER BY accommodation_name ASC
                    """);
            drivers = jdbcTemplate.queryForList("""
                    SELECT driver_id, first_name, last_name, phone_number, vehicle_type,
                           vehicle_registration_number, vehicle_capacity, current_latitude, current_longitude,
                           availability_status
                    FROM drivers
                    WHERE current_latitude IS NOT NULL AND current_longitude IS NOT NULL AND is_active = true
                    ORDER BY first_name ASC
                    """);
            devices = jdbcTemplate.queryForList("""
                    SELECT id, device_name, status, latitude, longitude
                    FROM devices
                    WHERE user_id = ? AND latitude IS NOT NULL AND longitude IS NOT NULL
                    ORDER BY device_name ASC
                    """, user.userId());
        }

        return Map.of("accommodations", accommodations, "drivers", drivers, "devices", devices);
    }

    public List<Map<String, Object>> findMapCoordinates(AuthenticatedUser user) {
        if (user.isAdmin()) {
            return jdbcTemplate.queryForList("""
                    SELECT id, device_name, status, latitude, longitude
                    FROM devices
                    WHERE latitude IS NOT NULL AND longitude IS NOT NULL
                    ORDER BY device_name ASC
                    """);
        }

        return jdbcTemplate.queryForList("""
                SELECT id, device_name, status, latitude, longitude
                FROM devices
                WHERE user_id = ? AND latitude IS NOT NULL AND longitude IS NOT NULL
                ORDER BY device_name ASC
                """, user.userId());
    }

    private String normalizeRoomName(Object roomName) {
        String value = String.valueOf(roomName == null ? "" : roomName).trim();
        return value.isEmpty() || "null".equalsIgnoreCase(value) ? "Unassigned Room" : value;
    }

    private String resolveSnapshotUrl(String filePath) {
        String trimmed = filePath == null ? "" : filePath.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("/")) {
            return trimmed;
        }
        String fileName = Paths.get(trimmed).getFileName().toString();
        return "/media/snapshots/" + fileName;
    }

    private List<Map<String, Object>> queryOptional(String sql, Object... args) {
        try {
            return jdbcTemplate.queryForList(sql, args);
        } catch (DataAccessException exception) {
            return List.of();
        }
    }

    private static final class RoomGroup {
        private final String roomName;
        private final List<Map<String, Object>> assets = new ArrayList<>();
        private long online;
        private long warning;
        private long offline;

        private RoomGroup(String roomName) {
            this.roomName = roomName;
        }

        private void add(Map<String, Object> row) {
            assets.add(row);
            String status = String.valueOf(row.getOrDefault("status", "")).toLowerCase();
            if (status.contains("online")) {
                online++;
            } else if (status.contains("warning")) {
                warning++;
            } else if (status.contains("offline")) {
                offline++;
            }
        }

        private Map<String, Object> toMap() {
            return Map.of(
                    "roomName", roomName,
                    "totalAssets", assets.size(),
                    "online", online,
                    "warning", warning,
                    "offline", offline,
                    "assets", assets
            );
        }
    }
}
