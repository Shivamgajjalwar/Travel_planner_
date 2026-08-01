package com.travelplanner.external.hotel;

import com.travelplanner.external.hotel.dto.HotelApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class HotelApiClient {

  private final RestClient restClient;

  @Value("${geo.api.key}")
  private String apiKey;

  public HotelApiClient(RestClient restClient) {
    this.restClient = restClient;
  }

  public HotelApiResponse getNearbyHotels(Double latitude, Double longitude) {

    String url = UriComponentsBuilder
        .fromHttpUrl("https://api.geoapify.com/v2/places")

        .queryParam("categories", "accommodation.hotel")

        .queryParam("filter",
            "circle:" + longitude + "," + latitude + ",10000")

        .queryParam("bias",
            "proximity:" + longitude + "," + latitude)

        .queryParam("limit", 10)

        .queryParam("apiKey", apiKey)

        .toUriString();

    return restClient.get()
        .uri(url)
        .retrieve()
        .body(HotelApiResponse.class);
  }
}