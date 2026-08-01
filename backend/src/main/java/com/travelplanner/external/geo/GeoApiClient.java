package com.travelplanner.external.geo;

import com.travelplanner.dto.destination.CitySearchResponseDto;
import com.travelplanner.dto.destination.CitySuggestionDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelplanner.external.geo.dto.GeoApiResponse;
import com.travelplanner.external.geo.dto.GeoFeature;
import com.travelplanner.external.geo.dto.GeoProperties;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StreamUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class GeoApiClient {
  private static final Logger log = LoggerFactory.getLogger(GeoApiClient.class);

  private final RestClient restClient;
  private final ObjectMapper objectMapper;

  @Value("${geo.api.key}")
  private String apiKey;

  public GeoApiClient(RestClient restClient, ObjectMapper objectMapper) {
    this.restClient = restClient;
    this.objectMapper = objectMapper;
  }

  public CitySearchResponseDto searchCities(String query) {

    String url = UriComponentsBuilder
        .fromHttpUrl("https://api.geoapify.com/v1/geocode/search")
        .queryParam("text", query)
        .queryParam("apiKey", apiKey)
        .toUriString();

    String sanitizedUrl = UriComponentsBuilder
        .fromHttpUrl("https://api.geoapify.com/v1/geocode/search")
        .queryParam("text", query)
        .toUriString();
    log.info("Geoapify request: url={}", sanitizedUrl);
    GeoApiResponse response = restClient.get()
        .uri(url)
        .exchange((request, providerResponse) -> {
          int status = providerResponse.getStatusCode().value();
          String rawJson = StreamUtils.copyToString(providerResponse.getBody(), StandardCharsets.UTF_8);
          log.info("Geoapify response: url={}, status={}, body={}", sanitizedUrl, status, rawJson);
          if (providerResponse.getStatusCode().isError()) {
            throw new IllegalStateException("Geoapify destination search failed with HTTP " + status + ".");
          }
          try {
            return objectMapper.readValue(rawJson, GeoApiResponse.class);
          } catch (JsonProcessingException ex) {
            String field = ex instanceof JsonMappingException mappingException && !mappingException.getPath().isEmpty()
                ? mappingException.getPathReference()
                : "unknown field";
            log.error("Geoapify deserialization failed: url={}, status={}, field={}, body={}",
                sanitizedUrl, status, field, rawJson, ex);
            throw new IllegalStateException("Geoapify returned an invalid destination response.", ex);
          }
        });

    List<CitySuggestionDto> cities = new ArrayList<>();

    if (response != null && response.getFeatures() != null) {

      for (GeoFeature feature : response.getFeatures()) {

        GeoProperties properties = feature.getProperties();

        CitySuggestionDto city = CitySuggestionDto.builder()
            .city(firstNonBlank(properties.getCity(), properties.getName(), properties.getState()))
            .state(properties.getState())
            .country(properties.getCountry())
            .formattedAddress(properties.getFormatted())
            .timezone(properties.getTimezone() == null ? null : properties.getTimezone().getName())
            .latitude(properties.getLatitude())
            .longitude(properties.getLongitude())
            .placeId(properties.getPlaceId())
            .build();

        cities.add(city);
      }
    }

    return CitySearchResponseDto.builder()
        .cities(cities)
        .build();
  }

  private String firstNonBlank(String... values) {
    for (String value : values) {
      if (value != null && !value.isBlank()) return value;
    }
    return null;
  }
}
