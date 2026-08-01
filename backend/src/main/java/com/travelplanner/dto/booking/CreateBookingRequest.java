package com.travelplanner.dto.booking;

import com.travelplanner.constants.BookingType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class CreateBookingRequest {

    @NotNull(message = "Trip ID is required")
    private Long tripId;

    @NotNull(message = "Booking type is required")
    private BookingType bookingType;

    @Size(max = 255, message = "Provider must not exceed 255 characters")
    private String provider;

    @Size(max = 255, message = "Provider booking ID must not exceed 255 characters")
    private String providerBookingId;

    @NotNull(message = "Travel date is required")
    @FutureOrPresent(message = "Travel date cannot be in the past")
    private LocalDate travelDate;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than zero")
    private Double amount;

    @NotBlank(message = "Currency is required")
    @Size(max = 10, message = "Currency must not exceed 10 characters")
    private String currency;

    @Size(max = 2000, message = "Notes must not exceed 2000 characters")
    private String notes;

    @Size(max = 120) private String airline;
    @Size(max = 80) private String flightNumber;
    @Size(max = 80) private String origin;
    @Size(max = 80) private String destination;
    @Size(max = 80) private String departure;
    @Size(max = 80) private String arrival;
    @Size(max = 40) private String duration;
    @DecimalMin(value = "0.0", inclusive = true) private Double estimatedFare;
    @jakarta.validation.constraints.Min(value = 1, message = "Passenger count must be at least one") private Integer passengerCount;
}
