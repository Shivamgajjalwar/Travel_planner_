package com.travelplanner.integration.flight.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FlightOption {
    private String flightNumber;
    private String airline;
    private String origin;
    private String destination;
    private String departureTime;
    private String arrivalTime;
    private String duration;
    private Double price;
    private String currency;
    private String transportType;
    private String availability;
}
