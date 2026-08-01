package com.travelplanner.service.impl;

import com.travelplanner.dto.weather.WeatherResponseDto;
import com.travelplanner.external.weather.WeatherApiClient;
import com.travelplanner.external.weather.dto.WeatherApiResponse;
import com.travelplanner.external.weather.dto.WeatherInfo;
import com.travelplanner.service.interfaces.WeatherService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WeatherServiceImpl implements WeatherService {

  private final WeatherApiClient weatherApiClient;

  public WeatherServiceImpl(WeatherApiClient weatherApiClient) {
    this.weatherApiClient = weatherApiClient;
  }

  @Override
  public WeatherResponseDto getCurrentWeather(Double latitude, Double longitude) {

    WeatherApiResponse response = weatherApiClient.getCurrentWeather(latitude, longitude);

    List<WeatherInfo> weatherList = response.getWeather();

    WeatherInfo weatherInfo = weatherList.isEmpty()
        ? new WeatherInfo()
        : weatherList.get(0);

    return WeatherResponseDto.builder()
        .temperature(response.getMain().getTemperature())
        .feelsLike(response.getMain().getFeelsLike())
        .humidity(response.getMain().getHumidity())
        .pressure(response.getMain().getPressure())
        .windSpeed(response.getWind().getSpeed())
        .condition(weatherInfo.getMain())
        .description(weatherInfo.getDescription())
        .icon(weatherInfo.getIcon())
        .sunrise(response.getSys() == null ? null : response.getSys().getSunrise())
        .sunset(response.getSys() == null ? null : response.getSys().getSunset())
        .timezoneOffset(response.getTimezone())
        .build();
  }
}
