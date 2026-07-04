package com.nearbyaccommodation.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;

/**
 * Spring configuration for application-wide beans.
 * Configures RestTemplate for making HTTP calls to external APIs like Google Distance Matrix.
 */
@Configuration
public class ApplicationConfig {

    /**
     * Create a RestTemplate bean for making HTTP requests to external APIs.
     * This is used by DistanceMatrixService to call Google Distance Matrix API.
     *
     * @param builder RestTemplateBuilder for configuring the RestTemplate
     * @return Configured RestTemplate bean
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(java.time.Duration.ofSeconds(5))
                .setReadTimeout(java.time.Duration.ofSeconds(10))
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
