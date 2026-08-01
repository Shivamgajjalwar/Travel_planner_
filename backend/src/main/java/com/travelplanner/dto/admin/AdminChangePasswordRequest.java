package com.travelplanner.dto.admin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record AdminChangePasswordRequest(@NotBlank String currentPassword, @NotBlank @Size(min=8, message="New password must contain at least 8 characters") String newPassword, @NotBlank String confirmPassword) { }
