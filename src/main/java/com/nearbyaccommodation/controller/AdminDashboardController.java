package com.nearbyaccommodation.controller;

import com.nearbyaccommodation.dto.AdminBookingLogRow;
import com.nearbyaccommodation.dto.AuthenticatedUser;
import com.nearbyaccommodation.security.SessionKeys;
import com.nearbyaccommodation.service.AdminDashboardService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    public AdminDashboardController(AdminDashboardService adminDashboardService) {
        this.adminDashboardService = adminDashboardService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        if (session.getAttribute(SessionKeys.AUTHENTICATED_USER) == null) {
            return "redirect:/dashboard";
        }
        AuthenticatedUser user = currentAdmin(session);
        String accessResult = requireAdmin(user);
        if (accessResult != null) {
            return accessResult;
        }
        model.addAttribute("currentUser", user);
        model.addAttribute("currentRole", "admin");
        model.addAttribute("isAdmin", true);
        model.addAttribute("totalRegisteredHotels", adminDashboardService.countRegisteredHotels());
        model.addAttribute("totalActiveDrivers", adminDashboardService.countActiveDrivers());
        model.addAttribute("totalSystemRevenueTzs", adminDashboardService.calculateSystemRevenueTzs());
        model.addAttribute("pendingGuestHouseApplications", adminDashboardService.findPendingGuestHouseApplications());
        model.addAttribute("ongoingBookings", adminDashboardService.findOngoingBookingLogRows());
        return "admin/dashboard";
    }

    @PostMapping("/accommodations/{id}/approve")
    public String approveAccommodation(@PathVariable Long id, RedirectAttributes redirectAttributes, HttpSession session) {
        String accessResult = requireAdmin(currentAdmin(session));
        if (accessResult != null) {
            return accessResult;
        }
        adminDashboardService.approveAccommodation(id);
        redirectAttributes.addFlashAttribute("dashboardMessage", "Application approved successfully.");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/accommodations/{id}/reject")
    public String rejectAccommodation(@PathVariable Long id, RedirectAttributes redirectAttributes, HttpSession session) {
        String accessResult = requireAdmin(currentAdmin(session));
        if (accessResult != null) {
            return accessResult;
        }
        adminDashboardService.rejectAccommodation(id);
        redirectAttributes.addFlashAttribute("dashboardMessage", "Application rejected successfully.");
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/dashboard/metrics")
    @ResponseBody
    public Map<String, Object> dashboardMetrics(HttpSession session) {
        AuthenticatedUser user = currentAdmin(session);
        if (user == null || !user.isAdmin()) {
            return Map.of("error", "Unauthorized");
        }
        long totalRooms = adminDashboardService.countTotalRooms();
        long pendingApps = adminDashboardService.countPendingApplications();
        return Map.of(
                "totalRegisteredHotels", adminDashboardService.countRegisteredHotels(),
                "totalActiveDrivers", adminDashboardService.countActiveDrivers(),
                "totalSystemRevenueTzs", adminDashboardService.calculateSystemRevenueTzs(),
                "totalRooms", totalRooms,
                "pendingApplications", pendingApps
        );
    }

    @GetMapping("/dashboard/bookings/latest")
    @ResponseBody
    public List<AdminBookingLogRow> latestBookings(HttpSession session) {
        AuthenticatedUser user = currentAdmin(session);
        if (user == null || !user.isAdmin()) {
            return List.of();
        }
        return adminDashboardService.findOngoingBookingLogRows();
    }

    private AuthenticatedUser currentAdmin(HttpSession session) {
        Object authenticatedUser = session.getAttribute(SessionKeys.AUTHENTICATED_USER);
        return authenticatedUser instanceof AuthenticatedUser user ? user : null;
    }

    private String requireAdmin(AuthenticatedUser user) {
        if (user == null) {
            return "redirect:/login";
        }
        if (!user.isAdmin()) {
            return "access-denied";
        }
        return null;
    }
}
