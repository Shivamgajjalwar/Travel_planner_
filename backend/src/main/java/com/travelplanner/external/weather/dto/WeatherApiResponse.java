package com.travelplanner.external.weather.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherApiResponse {

  private MainWeather main;

  private WindInfo wind;

  private SystemInfo sys;

  private Integer timezone;

  private List<WeatherInfo> weather;
}
