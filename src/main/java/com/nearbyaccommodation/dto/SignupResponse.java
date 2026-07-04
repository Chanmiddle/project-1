package com.nearbyaccommodation.dto;

public record SignupResponse(
        AuthenticatedUser user,
        String redirectUrl
) {
}
