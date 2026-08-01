package com.travelplanner.external.weather.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MainWeather {

  @JsonProperty("temp")
  private Double temperature;

  @JsonProperty("feels_like")
  private Double feelsLike;

  private Integer humidity;

  private Integer pressure;
}