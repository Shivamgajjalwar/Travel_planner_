package com.travelplanner.integration.cab;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelplanner.integration.cab.dto.CabSearchRequest;
import com.travelplanner.integration.cab.dto.OpenRouteServiceResponse;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class CabClient {

  private static final Logger log = LoggerFactory.getLogger(CabClient.class);

  private final RestClient restClient;
  private final ObjectMapper objectMapper;

  @Value("${openrouteservice.api.key}")
  private String apiKey;

  public CabClient(RestClient restClient,
      ObjectMapper objectMapper) {

    this.restClient = restClient;
    this.objectMapper = objectMapper;
  }

  public OpenRouteServiceResponse searchRoute(CabSearchRequest request) {

    try {

      log.info(
          "Cab route requested: pickup={}, drop={}",
          request.getPickupLocation(),
          request.getDropLocation());

      return restClient.get()
          .uri(uriBuilder -> uriBuilder
              .scheme("https")
              .host("api.openrouteservice.org")
              .path("/v2/directions/driving-car")
              .queryParam("api_key", apiKey)
              .queryParam(
                  "start",
                  request.getPickupLongitude() + "," + request.getPickupLatitude())
              .queryParam(
                  "end",
                  request.getDropLongitude() + "," + request.getDropLatitude())
              .build())
          .exchange((clientRequest, clientResponse) -> {

            String responseBody = StreamUtils.copyToString(
                clientResponse.getBody(),
                StandardCharsets.UTF_8);

            log.info(
                "OpenRouteService response: method={}, status={}, body={}",
                HttpMethod.GET,
                clientResponse.getStatusCode().value(),
                responseBody);

            if (clientResponse.getStatusCode().isError()) {

              throw new CabIntegrationException(
                  HttpStatus.BAD_GATEWAY,
                  "Unable to fetch cab routes.");
            }

            try {

              return objectMapper.readValue(
                  responseBody,
                  OpenRouteServiceResponse.class);

            } catch (JsonProcessingException ex) {

              log.error(
                  "Unable to parse OpenRouteService response",
                  ex);

              throw new CabIntegrationException(
                  HttpStatus.BAD_GATEWAY,
                  "Invalid response received from OpenRouteService.");
            }

          });

    } catch (ResourceAccessException ex) {

      log.error("OpenRouteService is unreachable.", ex);

      throw new CabIntegrationException(
          HttpStatus.GATEWAY_TIMEOUT,
          "OpenRouteService is temporarily unavailable.");
    }
  }
}