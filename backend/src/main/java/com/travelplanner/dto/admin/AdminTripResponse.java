package com.travelplanner.dto.admin;

import com.travelplanner.entity.TripStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AdminTripResponse(Long id, String tripName, String destination, Integer userId, String userName,
                                TripStatus status, LocalDate startDate, LocalDate endDate, BigDecimal budget,
                                LocalDateTime createdDate) { }
