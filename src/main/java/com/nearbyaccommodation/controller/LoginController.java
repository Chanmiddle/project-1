package com.nearbyaccommodation.controller;

import com.nearbyaccommodation.dto.AuthenticatedUser;
import com.nearbyaccommodation.dto.LoginRequest;
import com.nearbyaccommodation.security.JwtService;
import com.nearbyaccommodation.security.SessionKeys;
import com.nearbyaccommodation.service.AuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class LoginController {

    private final AuthenticationService authenticationService;
    private final JwtService jwtService;

    public LoginController(AuthenticationService authenticationService, JwtService jwtService) {
        this.authenticationService = authenticationService;
        this.jwtService = jwtService;
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        if (!model.containsAttribute("loginRequest")) {
            model.addAttribute("loginRequest", new LoginRequest());
        }
        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }

    @PostMapping("/login")
    public String login(
            @Valid @ModelAttribute("loginRequest") LoginRequest loginRequest,
            BindingResult bindingResult,
            HttpSession session,
            HttpServletRequest request
    ) {
        if (bindingResult.hasErrors()) {
            return "login";
        }

        try {
            AuthenticatedUser user = authenticationService.authenticate(loginRequest.getEmail(), loginRequest.getPassword());
            session.invalidate();
            session = request.getSession(true);
            session.setAttribute(SessionKeys.AUTHENTICATED_USER, user);
            return "redirect:/dashboard";
        } catch (IllegalArgumentException exception) {
            bindingResult.reject("login.failed", exception.getMessage());
            return "login";
        }
    }

    @PostMapping("/api/auth/login")
    @ResponseBody
    public ResponseEntity<?> loginApi(@Valid @RequestBody LoginRequest loginRequest, HttpSession session, HttpServletRequest request) {
        try {
            AuthenticatedUser user = authenticationService.authenticate(loginRequest.getEmail(), loginRequest.getPassword());
            session.invalidate();
            session = request.getSession(true);
            session.setAttribute(SessionKeys.AUTHENTICATED_USER, user);
            String redirectUrl = "/dashboard";
            return ResponseEntity.ok(Map.of("user", user, "token", jwtService.createToken(user), "redirectUrl", redirectUrl));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", exception.getMessage()));
        }
    }

    @PostMapping({"/logout", "/api/auth/logout"})
    @ResponseBody
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Signed out."));
    }
}
