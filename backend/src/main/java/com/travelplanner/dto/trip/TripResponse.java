package com.travelplanner.dto.trip;

import com.travelplanner.entity.TripStatus;
import com.travelplanner.entity.TripType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class TripResponse {
    private final Long id;
    private final String tripName;
    private final String destinationName;
    private final String destinationPlaceId;
    private final String destinationImageUrl;
    private final Double destinationLatitude;
    private final Double destinationLongitude;
    private final String description;
    private final String selectedHotelName;
    private final String hotelAddress;
    private final Integer travellers;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final BigDecimal budget;
    private final TripType tripType;
    private final TripStatus status;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final Integer createdById;
    private final String createdByEmail;
    private final String plannedTransportTypes;
    private final BigDecimal hotelCost;
}
