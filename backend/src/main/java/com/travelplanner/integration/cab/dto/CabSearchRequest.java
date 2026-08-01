package com.travelplanner.integration.cab.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Data
public class CabSearchRequest {

  @NotBlank(message = "Pickup location is required")
  private String pickupLocation;

  @NotBlank(message = "Drop location is required")
  private String dropLocation;

  @NotNull(message = "Pickup latitude is required")
  private Double pickupLatitude;

  @NotNull(message = "Pickup longitude is required")
  private Double pickupLongitude;

  @NotNull(message = "Drop latitude is required")
  private Double dropLatitude;

  @NotNull(message = "Drop longitude is required")
  private Double dropLongitude;

  @NotNull(message = "Travel date is required")
  @FutureOrPresent(message = "Travel date cannot be in the past")
  private LocalDate travelDate;

  @NotNull(message = "Passenger count is required")
  @Min(value = 1, message = "At least one passenger is required")
  @Max(value = 6, message = "A maximum of six passengers is allowed")
  private Integer passengers;
}