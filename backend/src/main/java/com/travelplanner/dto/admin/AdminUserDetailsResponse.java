package com.travelplanner.dto.admin;

import com.travelplanner.entity.Role;
import java.time.LocalDateTime;

public record AdminUserDetailsResponse(Integer id, String name, String email, String phone, String address,
                                       Role role, boolean enabled, LocalDateTime joinedDate, long tripCount,
                                       long bookingCount, long budgetCount, long expenseCount,
                                       long recommendationCount) {
}
