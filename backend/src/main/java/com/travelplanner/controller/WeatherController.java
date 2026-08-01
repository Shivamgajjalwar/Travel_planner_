package com.travelplanner.controller;

import com.travelplanner.dto.weather.WeatherResponseDto;
import com.travelplanner.service.interfaces.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

  private final WeatherService weatherService;

  public WeatherController(WeatherService weatherService) {
    this.weatherService = weatherService;
  }

  @GetMapping("/current")
  public ResponseEntity<WeatherResponseDto> getCurrentWeather(
      @RequestParam Double lat,
      @RequestParam Double lon) {

    WeatherResponseDto response = weatherService.getCurrentWeather(lat, lon);

    return ResponseEntity.ok(response);
  }
}