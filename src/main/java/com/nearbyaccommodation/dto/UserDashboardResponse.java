package com.nearbyaccommodation.dto;

import java.math.BigDecimal;
import java.util.List;

public record UserDashboardResponse(
        AuthenticatedUser profile,
        UserDashboardMetrics metrics,
        List<UserDashboardSiteRow> latestWebSites
) {

    public record UserDashboardMetrics(
            long requestWebSites,
            long requestMedia,
            long devices,
            long deviceAlerts
    ) {
    }

    public record UserDashboardSiteRow(
            long rowNumber,
            String website,
            String status,
            String user,
            BigDecimal totalAmountTzs
    ) {
    }
}
