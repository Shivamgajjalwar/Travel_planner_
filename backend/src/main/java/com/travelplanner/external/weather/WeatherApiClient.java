package com.travelplanner.external.weather;

import com.travelplanner.external.weather.dto.WeatherApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class WeatherApiClient {
  private static final Logger log = LoggerFactory.getLogger(WeatherApiClient.class);

  private final RestClient restClient;

  @Value("${weather.api.key}")
  private String apiKey;

  public WeatherApiClient(RestClient restClient) {
    this.restClient = restClient;
  }

  public WeatherApiResponse getCurrentWeather(Double latitude, Double longitude) {

    String sanitizedUrl = "https://api.openweathermap.org/data/2.5/weather?lat=" + latitude
        + "&lon=" + longitude + "&units=metric";
    log.info("OpenWeather request: url={}", sanitizedUrl);

    String url = UriComponentsBuilder
        .fromHttpUrl("https://api.openweathermap.org/data/2.5/weather")
        .queryParam("lat", latitude)
        .queryParam("lon", longitude)
        .queryParam("appid", apiKey)
        .queryParam("units", "metric")
        .toUriString();

    ResponseEntity<WeatherApiResponse> response = restClient.get()
        .uri(url)
        .retrieve()
        .toEntity(WeatherApiResponse.class);
    log.info("OpenWeather response: url={}, status={}", sanitizedUrl, response.getStatusCode().value());
    return response.getBody();
  }
}
