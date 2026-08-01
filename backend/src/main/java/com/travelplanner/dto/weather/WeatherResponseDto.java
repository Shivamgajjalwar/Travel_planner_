package com.travelplanner.dto.weather;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeatherResponseDto {

  private Double temperature;

  private Double feelsLike;

  private Integer humidity;

  private Integer pressure;

  private Double windSpeed;

  private String condition;

  private String description;

  private String icon;

  private Long sunrise;

  private Long sunset;

  private Integer timezoneOffset;
}
