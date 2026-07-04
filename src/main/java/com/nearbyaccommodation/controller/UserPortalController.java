package com.nearbyaccommodation.controller;

import com.nearbyaccommodation.dto.AuthenticatedUser;
import com.nearbyaccommodation.security.SessionKeys;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UserPortalController {

    @GetMapping({"/"})
    public String root() {
        return "index";
    }

    @GetMapping({"/portal"})
    public String portal(HttpSession session, Model model) {
        AuthenticatedUser user = session.getAttribute(SessionKeys.AUTHENTICATED_USER) instanceof AuthenticatedUser u ? u : null;
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("currentUser", user);
        model.addAttribute("isAdmin", user.isAdmin());
        return "portal";
    }

    @GetMapping("/zanzibar-realtime")
    public String zanzibarRealtime() {
        return "zanzibar-realtime";
    }
}
