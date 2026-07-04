package com.nearbyaccommodation.controller;

import com.nearbyaccommodation.dto.AuthenticatedUser;
import com.nearbyaccommodation.security.SessionKeys;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardPageController {

    @GetMapping("/devices")
    public String devices() {
        return "redirect:/rooms";
    }

    @GetMapping("/rooms")
    public String rooms(Model model, HttpSession session) {
        return page(model, session, "rooms", "Rooms Selection", "Manage assets by physical spaces instead of raw asset inventory.");
    }

    @GetMapping("/users")
    public String users(Model model, HttpSession session) {
        return page(model, session, "users", "Users", "Active member directory and access status.");
    }

    @GetMapping("/snapshots")
    public String snapshots(Model model, HttpSession session) {
        return page(model, session, "snapshots", "Snapshots", "Live media captures from the configured snapshot source.");
    }

    @GetMapping("/settings")
    public String settings(Model model, HttpSession session) {
        return page(model, session, "settings", "Settings", "Role-specific application and profile configuration.");
    }

    @GetMapping("/reports")
    public String reports(Model model, HttpSession session) {
        return page(model, session, "reports", "Reports", "Requests trending, operational feedback, and service analytics.");
    }

    @GetMapping("/support")
    public String support(Model model, HttpSession session) {
        return page(model, session, "support", "Customer Service & Support", "Review incoming support tickets and user help requests.");
    }

    @GetMapping("/help")
    public String help(Model model, HttpSession session) {
        return page(model, session, "help", "Help", "FAQs and support request intake.");
    }

    private String page(Model model, HttpSession session, String pageType, String title, String description) {
        Object authenticatedUser = session.getAttribute(SessionKeys.AUTHENTICATED_USER);
        AuthenticatedUser user = authenticatedUser instanceof AuthenticatedUser sessionUser ? sessionUser : null;
        if (user != null && !user.isAdmin() && ("users".equals(pageType) || "support".equals(pageType))) {
            return "redirect:/dashboard";
        }
        model.addAttribute("currentUser", user);
        model.addAttribute("currentRole", user != null && user.isAdmin() ? "admin" : "enduser");
        model.addAttribute("isAdmin", user != null && user.isAdmin());
        model.addAttribute("pageType", pageType);
        model.addAttribute("pageTitle", title);
        model.addAttribute("pageDescription", description);
        return "admin/page";
    }
}
