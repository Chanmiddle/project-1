package com.nearbyaccommodation.service;

import com.nearbyaccommodation.dto.RegistrationRequest;
import com.nearbyaccommodation.entity.Admin;
import com.nearbyaccommodation.entity.User;
import com.nearbyaccommodation.repository.AdminRepository;
import com.nearbyaccommodation.repository.UserRepository;
import java.util.Locale;
import java.util.Objects;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private static final String DEFAULT_ADMIN_LEVEL = "PLATFORM_ADMIN";

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            UserRepository userRepository,
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerUser(RegistrationRequest request) {
        validateRegistrationRequest(request);
        User user = buildUser(request, "enduser");
        return userRepository.save(user);
    }

    @Transactional
    public Admin registerAdmin(RegistrationRequest request) {
        validateRegistrationRequest(request);
        User user = userRepository.save(buildUser(request, "admin"));

        Admin admin = new Admin();
        admin.setUser(user);
        admin.setAdminLevel(DEFAULT_ADMIN_LEVEL);
        admin.setActive(true);
        return adminRepository.save(admin);
    }

    public boolean hasAnyAdmin() {
        return adminRepository.count() > 0;
    }

    private User buildUser(RegistrationRequest request, String userType) {
        User user = new User();
        user.setFirstName(normalizeName(request.getFirstName()));
        user.setLastName(normalizeName(request.getLastName()));
        user.setEmail(normalizeEmail(request.getEmail()));
        user.setPhoneNumber(normalizePhone(request.getPhoneNumber()));
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setUserType(userType);
        user.setActive(true);
        return user;
    }

    private void validateRegistrationRequest(RegistrationRequest request) {
        if (!Objects.equals(request.getPassword(), request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        String email = normalizeEmail(request.getEmail());
        String phoneNumber = normalizePhone(request.getPhoneNumber());

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException("An account with this phone number already exists.");
        }
    }

    private String normalizeName(String value) {
        return value == null ? "" : value.trim();
    }

    private String normalizeEmail(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizePhone(String value) {
        return value == null ? "" : value.trim();
    }
}
