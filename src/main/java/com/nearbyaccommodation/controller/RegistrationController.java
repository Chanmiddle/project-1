package com.nearbyaccommodation.controller;

import com.nearbyaccommodation.dto.RegistrationRequest;
import com.nearbyaccommodation.entity.Admin;
import com.nearbyaccommodation.entity.User;
import com.nearbyaccommodation.security.JwtService;
import com.nearbyaccommodation.security.SessionKeys;
import com.nearbyaccommodation.service.UserDashboardService;
import com.nearbyaccommodation.service.RegistrationService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController {

    private final RegistrationService registrationService;
    private final UserDashboardService userDashboardService;
    private final JwtService jwtService;

    public RegistrationController(
            RegistrationService registrationService,
            UserDashboardService userDashboardService,
            JwtService jwtService
    ) {
        this.registrationService = registrationService;
        this.userDashboardService = userDashboardService;
        this.jwtService = jwtService;
    }

    @GetMapping("/register/user")
    public String userRegistrationForm(Model model) {
        addRegistrationRequestIfMissing(model);
        return "register-user";
    }

    @PostMapping("/register/user")
    public String registerUser(
            @Valid @ModelAttribute("registrationRequest") RegistrationRequest registrationRequest,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            HttpSession session
    ) {
        if (bindingResult.hasErrors()) {
            return "register-user";
        }

        User user;
        try {
            user = registrationService.registerUser(registrationRequest);
        } catch (IllegalArgumentException exception) {
            bindingResult.reject("registration.failed", exception.getMessage());
            return "register-user";
        }

        session.setAttribute(SessionKeys.AUTHENTICATED_USER, userDashboardService.toAuthenticatedUser(user));
        redirectAttributes.addFlashAttribute("dashboardMessage", "User account created successfully.");
        return "redirect:/portal";
    }

    @PostMapping("/api/auth/signup")
    @ResponseBody
    public ResponseEntity<?> signupApi(@Valid @RequestBody RegistrationRequest registrationRequest, HttpSession session) {
        try {
            User user = registrationService.registerUser(registrationRequest);
            var authenticatedUser = userDashboardService.toAuthenticatedUser(user);
            session.setAttribute(SessionKeys.AUTHENTICATED_USER, authenticatedUser);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("user", authenticatedUser, "token", jwtService.createToken(authenticatedUser), "redirectUrl", "/portal"));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
        }
    }

    @GetMapping("/register/admin")
    public String adminRegistrationForm(Model model, HttpSession session) {
        if (!isAuthorizedAdminBootstrapOrSession(session)) {
            return "access-denied";
        }
        addRegistrationRequestIfMissing(model);
        return "register-admin";
    }

    @PostMapping("/register/admin")
    public String registerAdmin(
            @Valid @ModelAttribute("registrationRequest") RegistrationRequest registrationRequest,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            HttpSession session
    ) {
        if (bindingResult.hasErrors()) {
            return "register-admin";
        }

        if (!isAuthorizedAdminBootstrapOrSession(session)) {
            return "access-denied";
        }

        try {
            Admin admin = registrationService.registerAdmin(registrationRequest);
            session.setAttribute(SessionKeys.AUTHENTICATED_USER, userDashboardService.toAuthenticatedUser(admin.getUser()));
        } catch (IllegalArgumentException exception) {
            bindingResult.reject("registration.failed", exception.getMessage());
            return "register-admin";
        }

        redirectAttributes.addFlashAttribute("dashboardMessage", "Admin account created successfully.");
        return "redirect:/admin/dashboard";
    }

    private boolean isAuthorizedAdminBootstrapOrSession(HttpSession session) {
        if (!registrationService.hasAnyAdmin()) {
            return true;
        }
        Object authenticatedUser = session.getAttribute(SessionKeys.AUTHENTICATED_USER);
        return authenticatedUser instanceof com.nearbyaccommodation.dto.AuthenticatedUser user && user.isAdmin();
    }

    private void addRegistrationRequestIfMissing(Model model) {
        if (!model.containsAttribute("registrationRequest")) {
            model.addAttribute("registrationRequest", new RegistrationRequest());
        }
    }
}
