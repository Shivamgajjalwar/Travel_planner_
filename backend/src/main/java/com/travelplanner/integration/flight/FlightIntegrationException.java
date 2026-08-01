package com.travelplanner.integration.flight;

import org.springframework.http.HttpStatus;

public class FlightIntegrationException extends RuntimeException {
    private final HttpStatus status;
    public FlightIntegrationException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
    public HttpStatus getStatus() { return status; }
}
