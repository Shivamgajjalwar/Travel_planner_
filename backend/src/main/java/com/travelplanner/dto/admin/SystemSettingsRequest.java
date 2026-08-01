package com.travelplanner.dto.admin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
public record SystemSettingsRequest(@NotBlank String applicationName, @NotBlank @Email String supportEmail, @NotBlank String defaultCurrency, @NotBlank String defaultTimeZone, boolean allowUserRegistration, boolean maintenanceMode) { }
