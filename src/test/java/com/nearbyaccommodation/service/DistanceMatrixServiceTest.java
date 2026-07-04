package com.nearbyaccommodation.service;

import com.nearbyaccommodation.utility.GoogleApiKeyProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DistanceMatrixServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private GoogleApiKeyProvider apiKeyProvider;

    private DistanceMatrixService distanceMatrixService;

    @BeforeEach
    void setUp() {
        distanceMatrixService = new DistanceMatrixService(
                restTemplate, apiKeyProvider,
                new BigDecimal("3000"), new BigDecimal("1200")
        );
    }

    @Test
    void calculateFareTzs_WithValidDistance_ReturnsCorrectFare() {
        BigDecimal fare = distanceMatrixService.calculateFareTzs(10000);
        assertEquals(new BigDecimal("15000"), fare);
    }

    @Test
    void calculateFareTzs_WithZeroDistance_ReturnsBaseFare() {
        BigDecimal fare = distanceMatrixService.calculateFareTzs(0);
        assertEquals(new BigDecimal("3000"), fare);
    }

    @Test
    void calculateFareTzs_WithNullDistance_ReturnsBaseFare() {
        BigDecimal fare = distanceMatrixService.calculateFareTzs(null);
        assertEquals(new BigDecimal("3000"), fare);
    }

    @Test
    void calculateFareTzs_WithPartialKm_CalculatesCorrectly() {
        BigDecimal fare = distanceMatrixService.calculateFareTzs(500);
        assertEquals(new BigDecimal("3600"), fare);
    }
}
