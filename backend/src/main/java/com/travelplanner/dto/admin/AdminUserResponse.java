package com.travelplanner.dto.admin;

import com.travelplanner.entity.Role;
import java.time.LocalDateTime;

public record AdminUserResponse(Integer id, String name, String email, Role role, boolean enabled,
                                LocalDateTime joinedDate, long tripCount, long bookingCount) {
}
