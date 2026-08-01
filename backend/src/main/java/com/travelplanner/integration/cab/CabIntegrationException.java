package com.travelplanner.integration.cab;

import org.springframework.http.HttpStatus;

public class CabIntegrationException extends RuntimeException {

  private final HttpStatus status;

  public CabIntegrationException(HttpStatus status, String message) {
    super(message);
    this.status = status;
  }

  public HttpStatus getStatus() {
    return status;
  }
}