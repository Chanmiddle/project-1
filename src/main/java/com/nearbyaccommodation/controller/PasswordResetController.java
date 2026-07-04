package com.nearbyaccommodation.controller;

import com.nearbyaccommodation.entity.User;
import com.nearbyaccommodation.repository.UserRepository;
import com.nearbyaccommodation.service.EmailService;
import com.nearbyaccommodation.service.RealtimeService;
import jakarta.servlet.http.HttpServletRequest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class PasswordResetController {

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final RealtimeService realtimeService;
    private final PasswordEncoder passwordEncoder;

    private final ConcurrentHashMap<String, VerificationRequest> verificationStore = new ConcurrentHashMap<>();
    private static final SecureRandom RANDOM = new SecureRandom();

    public PasswordResetController(
            UserRepository userRepository,
            EmailService emailService,
            RealtimeService realtimeService,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.realtimeService = realtimeService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    @ResponseBody
    public ResponseEntity<?> sendResetLink(@RequestBody Map<String, String> body, HttpServletRequest request) {
        String email = body.getOrDefault("email", "").trim().toLowerCase();
        if (email.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email is required"));
        }

        User user = userRepository.findByEmailIgnoreCase(email).orElse(null);
        if (user == null) {
            return ResponseEntity.ok(Map.of("message", "If the email exists, a reset link has been sent"));
        }

        String requestId = UUID.randomUUID().toString().substring(0, 8);
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        verificationStore.put(requestId, new VerificationRequest(email, code, Instant.now().plus(Duration.ofMinutes(10))));

        String token = UUID.randomUUID().toString();
        user.setPasswordResetToken(token);
        user.setPasswordResetTokenExpiry(Instant.now().plus(Duration.ofHours(1)));
        userRepository.save(user);

        realtimeService.broadcastVerificationCode(requestId, code, email);

        try {
            String resetUrl = request.getScheme() + "://" + request.getServerName()
                    + ":" + request.getServerPort() + "/reset-password?token=" + token;
            emailService.sendPasswordReset(email, resetUrl);
        } catch (Exception ignored) {}

        return ResponseEntity.ok(Map.of(
                "message", "If the email exists, a reset link has been sent",
                "requestId", requestId,
                "email", email
        ));
    }

    @PostMapping("/api/auth/verify-reset-code")
    @ResponseBody
    public ResponseEntity<?> verifyResetCode(@RequestBody Map<String, String> body) {
        String requestId = body.get("requestId");
        String code = body.get("code");
        String password = body.get("password");
        String confirmPassword = body.get("confirmPassword");

        if (requestId == null || code == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Missing verification data"));
        }

        VerificationRequest vr = verificationStore.get(requestId);
        if (vr == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired verification request"));
        }
        if (Instant.now().isAfter(vr.expiresAt())) {
            verificationStore.remove(requestId);
            return ResponseEntity.badRequest().body(Map.of("message", "Verification code has expired"));
        }
        if (!vr.code().equals(code.trim())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid verification code"));
        }

        if (password == null || password.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("message", "Password must be at least 6 characters"));
        }
        if (!password.equals(confirmPassword)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Passwords do not match"));
        }

        User user = userRepository.findByEmailIgnoreCase(vr.email()).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "User not found"));
        }

        user.setPasswordHash(passwordEncoder.encode(password));
        user.setPasswordResetToken(null);
        user.setPasswordResetTokenExpiry(null);
        userRepository.save(user);

        verificationStore.remove(requestId);

        return ResponseEntity.ok(Map.of("message", "Password reset successful. You can now login."));
    }

    @GetMapping("/reset-password")
    public String resetPasswordForm(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    @ResponseBody
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        String token = body.get("token");
        String password = body.get("password");
        String confirmPassword = body.get("confirmPassword");

        if (token == null || token.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid reset token"));
        }
        if (password == null || password.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("message", "Password must be at least 6 characters"));
        }
        if (!password.equals(confirmPassword)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Passwords do not match"));
        }

        User user = userRepository.findByPasswordResetToken(token).orElse(null);
        if (user == null || user.getPasswordResetTokenExpiry() == null
                || user.getPasswordResetTokenExpiry().isBefore(Instant.now())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired reset token"));
        }

        user.setPasswordHash(passwordEncoder.encode(password));
        user.setPasswordResetToken(null);
        user.setPasswordResetTokenExpiry(null);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Password reset successful. You can now login."));
    }

    private record VerificationRequest(String email, String code, Instant expiresAt) {}
}