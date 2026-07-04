package com.nearbyaccommodation.controller;

import com.nearbyaccommodation.dto.AuthenticatedUser;
import com.nearbyaccommodation.security.AuthContextResolver;
import com.nearbyaccommodation.security.SessionKeys;
import com.nearbyaccommodation.service.UserDashboardService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class DashboardController {

    private final UserDashboardService userDashboardService;
    private final AuthContextResolver authContextResolver;

    public DashboardController(
            UserDashboardService userDashboardService,
            AuthContextResolver authContextResolver
    ) {
        this.userDashboardService = userDashboardService;
        this.authContextResolver = authContextResolver;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Object authenticatedUser = session.getAttribute(SessionKeys.AUTHENTICATED_USER);
        if (!(authenticatedUser instanceof AuthenticatedUser user)) {
            return "redirect:/login";
        }
        if (!user.isAdmin()) {
            return "redirect:/portal";
        }
        model.addAttribute("currentUser", user);
        model.addAttribute("currentRole", "admin");
        model.addAttribute("isAdmin", true);
        return "admin/dashboard";
    }

    @GetMapping("/api/dashboard/me")
    @ResponseBody
    public ResponseEntity<?> currentUserDashboard(HttpServletRequest request) {
        AuthenticatedUser user = authContextResolver.resolve(request)
                .orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(userDashboardService.findDashboardForUser(user.userId()));
    }
}
