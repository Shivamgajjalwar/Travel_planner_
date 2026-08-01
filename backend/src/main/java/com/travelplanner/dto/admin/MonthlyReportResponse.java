package com.travelplanner.dto.admin;
public record MonthlyReportResponse(String month, long userRegistrations, long tripsCreated, long bookingsCreated) { }
