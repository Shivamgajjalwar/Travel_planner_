package com.travelplanner.integration.cab.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CabOption {

  // Cab Details
  private String cabType; // Mini, Sedan, SUV
  private String vehicleModel; // Swift Dzire, Ertiga, Innova
  private String vehicleNumber; // MH12AB1234
  private String driverName; // Rahul Sharma
  private Double driverRating; // 4.8

  // Trip Details
  private String pickupLocation;
  private String dropLocation;
  private Double distance; // In kilometers
  private String estimatedDuration; // Example: "18 mins"

  // Fare Details
  private Double estimatedFare;
  private String currency;

  // Transport Details
  private String transportType; // CAB
  private String availability; // AVAILABLE
}