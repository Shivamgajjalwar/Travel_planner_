package com.travelplanner.integration.cab.dto;

import java.util.List;
import lombok.Getter;

@Getter
public class CabSearchResponse {

  private final List<CabOption> cabs;
  private final String message;

  public CabSearchResponse(List<CabOption> cabs) {
    this(cabs, null);
  }

  public CabSearchResponse(List<CabOption> cabs, String message) {
    this.cabs = cabs;
    this.message = message;
  }
}