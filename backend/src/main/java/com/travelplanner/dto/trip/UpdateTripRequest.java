package com.travelplanner.dto.trip;

import com.travelplanner.entity.TripStatus;
import com.travelplanner.entity.TripType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class UpdateTripRequest {

    @NotBlank(message = "Trip name is required")
    @Size(max = 150, message = "Trip name must not exceed 150 characters")
    private String tripName;

    @NotBlank(message = "Destination name is required")
    @Size(max = 255, message = "Destination name must not exceed 255 characters")
    private String destinationName;

    @Size(max = 255, message = "Destination place ID must not exceed 255 characters")
    private String destinationPlaceId;

    @Size(max = 1000, message = "Destination image URL must not exceed 1000 characters")
    private String destinationImageUrl;

    private Double destinationLatitude;
    private Double destinationLongitude;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotBlank(message = "Hotel name is required")
    private String selectedHotelName;

    @NotBlank(message = "Hotel address is required")
    private String hotelAddress;

    @NotNull(message = "Travellers count is required")
    @Min(value = 1, message = "Travellers count must be at least 1")
    private Integer travellers;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @DecimalMin(value = "0.0", inclusive = true, message = "Budget must be zero or positive")
    private BigDecimal budget;

    @NotNull(message = "Trip type is required")
    private TripType tripType;

    @NotNull(message = "Trip status is required")
    private TripStatus status;
}
