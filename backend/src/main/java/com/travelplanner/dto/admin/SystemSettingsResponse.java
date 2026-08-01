package com.travelplanner.dto.admin;
public record SystemSettingsResponse(String applicationName, String supportEmail, String defaultCurrency, String defaultTimeZone, boolean allowUserRegistration, boolean maintenanceMode) { }
