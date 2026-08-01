package com.travelplanner.external.places;

import com.travelplanner.external.places.dto.PlacesApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class PlacesApiClient {

  private final RestClient restClient;

  @Value("${geo.api.key}")
  private String apiKey;

  public PlacesApiClient(RestClient restClient) {
    this.restClient = restClient;
  }

  public PlacesApiResponse getNearbyPlaces(Double latitude, Double longitude) {

    String url = UriComponentsBuilder
        .fromHttpUrl("https://api.geoapify.com/v2/places")

        // Better tourist categories
        .queryParam(
            "categories",
            "tourism.sights")

        // Search within 10 km
        .queryParam("filter",
            "circle:" + longitude + "," + latitude + ",10000")

        // Sort nearest first
        .queryParam("bias",
            "proximity:" + longitude + "," + latitude)

        // Maximum results
        .queryParam("limit", 10)

        .queryParam("apiKey", apiKey)

        .toUriString();

    return restClient.get()
        .uri(url)
        .retrieve()
        .body(PlacesApiResponse.class);
  }
}