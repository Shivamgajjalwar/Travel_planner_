package com.travelplanner.dto.admin;
public record ReportOverviewResponse(long totalUsers, long activeUsers, long disabledUsers, long totalTrips, long plannedTrips, long confirmedTrips, long completedTrips, long cancelledTrips, long totalFlightBookings, long totalTrainBookings, long totalCabBookings, long totalBudgets, long totalExpenses, long totalRecommendations) { }
