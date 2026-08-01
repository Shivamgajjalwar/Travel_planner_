package com.travelplanner.dto.admin;

import java.time.LocalDateTime;

public record RecentActivityResponse(
        String type,
        String title,
        String user,
        LocalDateTime date,
        String status) {
}
