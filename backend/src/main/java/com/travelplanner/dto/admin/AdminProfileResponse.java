package com.travelplanner.dto.admin;
import com.travelplanner.entity.Role;
import java.time.LocalDateTime;
public record AdminProfileResponse(String fullName, String email, Role role, String employeeId, String phone, String department, LocalDateTime createdDate, LocalDateTime lastLogin) { }
