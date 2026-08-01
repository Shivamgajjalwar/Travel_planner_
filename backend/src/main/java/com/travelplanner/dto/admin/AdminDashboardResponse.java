package com.travelplanner.dto.admin;

public record AdminDashboardResponse(
        long totalUsers,
        long totalTrips,
        long plannedTrips,
        long confirmedTrips,
        long completedTrips,
        long cancelledTrips,
        long flightBookings,
        long trainBookings,
        long cabBookings,
        long budgetsCreated,
        long expensesRecorded,
        long recommendationsAvailable) {
}
