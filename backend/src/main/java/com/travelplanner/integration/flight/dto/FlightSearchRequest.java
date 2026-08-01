package com.travelplanner.integration.flight.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FlightSearchRequest {
    @NotBlank(message = "Origin is required")
    private String origin;
    @NotBlank(message = "Destination is required")
    private String destination;
    @NotNull(message = "Travel date is required")
    @FutureOrPresent(message = "Travel date cannot be in the past")
    private LocalDate travelDate;
    @NotNull(message = "Passenger count is required")
    @Min(value = 1, message = "At least one passenger is required")
    @Max(value = 9, message = "A maximum of nine passengers is allowed")
    private Integer passengers;
}
