package com.nearbyaccommodation.utility;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Utility class to securely manage Google API keys loaded from environment variables.
 * This class ensures API keys are NEVER exposed in source code or frontend.
 *
 * Security best practices implemented:
 * - Server-side key (for Distance Matrix API) is kept on backend only
 * - Browser key (for Maps JS API) is passed securely to frontend via Thymeleaf template engine
 * - Keys are loaded from environment variables, not hardcoded
 * - If keys are missing, the application will still run but with limited functionality
 */
@Component
public class GoogleApiKeyProvider {

    private static final Logger log = LoggerFactory.getLogger(GoogleApiKeyProvider.class);

    private final String backendApiKey;
    private final String browserApiKey;

    public GoogleApiKeyProvider(
            @Value("${google.maps.api-key:}") String backendApiKey,
            @Value("${google.maps.browser-api-key:}") String browserApiKey) {

        this.backendApiKey = backendApiKey;
        this.browserApiKey = browserApiKey;

        if (backendApiKey == null || backendApiKey.trim().isEmpty()) {
            log.warn("Google Maps backend API key (google.maps.api-key) is not configured. Distance Matrix API calls will fail.");
        }
        if (browserApiKey == null || browserApiKey.trim().isEmpty()) {
            log.warn("Google Maps browser API key (google.maps.browser-api-key) is not configured. Map display will fail.");
        }
    }

    /**
     * Get the backend API key for server-side Google API calls (Distance Matrix API).
     * This key should NEVER be exposed to the frontend.
     *
     * @return Backend API key for Distance Matrix API calls
     */
    public String getBackendApiKey() {
        return backendApiKey;
    }

    /**
     * Get the browser API key for frontend Google Maps JavaScript API.
     * This key is restricted in Google Cloud Console to only allow Maps JS API calls.
     *
     * @return Browser API key for Google Maps JavaScript API
     */
    public String getBrowserApiKey() {
        return browserApiKey;
    }

    /**
     * Check if backend API key is configured
     * @return true if backend key is properly configured, false otherwise
     */
    public boolean isBackendApiKeyConfigured() {
        return backendApiKey != null && !backendApiKey.trim().isEmpty();
    }

    /**
     * Check if browser API key is configured
     * @return true if browser key is properly configured, false otherwise
     */
    public boolean isBrowserApiKeyConfigured() {
        return browserApiKey != null && !browserApiKey.trim().isEmpty();
    }
}
