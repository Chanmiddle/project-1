package com.nearbyaccommodation.service;

import com.nearbyaccommodation.dto.AuthenticatedUser;
import com.nearbyaccommodation.entity.User;
import com.nearbyaccommodation.repository.UserRepository;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final UserDashboardService userDashboardService;
    private final PasswordEncoder passwordEncoder;

    public AuthenticationService(
            UserRepository userRepository,
            UserDashboardService userDashboardService,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.userDashboardService = userDashboardService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public AuthenticatedUser authenticate(String email, String password) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .filter(User::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        return userDashboardService.toAuthenticatedUser(user);
    }
}
