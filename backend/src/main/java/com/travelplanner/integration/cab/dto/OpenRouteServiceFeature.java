package com.travelplanner.integration.cab.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenRouteServiceFeature {

  private Properties properties;

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Properties {

    private Summary summary;
  }

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Summary {

    private Double distance;

    private Double duration;
  }
}