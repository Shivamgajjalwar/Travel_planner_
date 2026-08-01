package com.travelplanner.integration.flight.dto;

import java.util.List;
import lombok.Getter;

@Getter
public class FlightSearchResponse {
    private final List<FlightOption> flights;
    private final String message;

    public FlightSearchResponse(List<FlightOption> flights) {
        this(flights, null);
    }

    public FlightSearchResponse(List<FlightOption> flights, String message) {
        this.flights = flights;
        this.message = message;
    }
}
