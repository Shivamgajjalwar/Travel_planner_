package com.travelplanner.dto.admin;

import com.travelplanner.entity.TripStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record AdminTripDetailsResponse(Long id, String tripName, String destination, String description,
        String traveler, String email, TripStatus status, LocalDate startDate, LocalDate endDate, BigDecimal budget,
        LocalDateTime createdDate, long expenses, boolean budgetCreated, long flightBookings, long trainBookings,
        long cabBookings, long recommendations, List<String> timeline) { }
