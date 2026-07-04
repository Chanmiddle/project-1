package com.nearbyaccommodation.dto;

public record AuthenticatedUser(
        Long userId,
        String firstName,
        String lastName,
        String email,
        String userType
) {
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(userType);
    }
}
