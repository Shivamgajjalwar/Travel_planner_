package com.travelplanner.service.interfaces;

import com.travelplanner.dto.weather.WeatherResponseDto;

public interface WeatherService {

  WeatherResponseDto getCurrentWeather(Double latitude, Double longitude);

}