package com.travelplanner.external.weather.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SystemInfo {
  private Long sunrise;
  private Long sunset;
}
