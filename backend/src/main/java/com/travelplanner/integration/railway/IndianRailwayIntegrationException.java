package com.travelplanner.integration.railway;

import org.springframework.http.HttpStatus;

public class IndianRailwayIntegrationException extends RuntimeException {
    private final HttpStatus status;
    public IndianRailwayIntegrationException(HttpStatus status, String message) { super(message); this.status = status; }
    public HttpStatus getStatus() { return status; }
}
