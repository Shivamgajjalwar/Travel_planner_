package com.travelplanner.integration.flight;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelplanner.config.AviationstackProperties;
import com.travelplanner.integration.flight.dto.AviationstackResponse;
import com.travelplanner.integration.flight.dto.FlightSearchRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class AviationstackClient {
    private static final Logger log = LoggerFactory.getLogger(AviationstackClient.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final AirportCodeResolver airportCodeResolver;
    private final String apiKey;
    private final String baseUrl;

    public AviationstackClient(@Qualifier("aviationstackRestClient") RestClient restClient,
                               AviationstackProperties properties,
                               ObjectMapper objectMapper,
                               AirportCodeResolver airportCodeResolver) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
        this.airportCodeResolver = airportCodeResolver;
        this.apiKey = properties.getApi().getKey();
        this.baseUrl = properties.getBase().getUrl();
    }

    public AviationstackResponse searchFlights(FlightSearchRequest request) {
        log.info("Flight airport code resolution requested: origin={}, destination={}",
                request.getOrigin(), request.getDestination());
        String originCode = airportCodeResolver.resolve(request.getOrigin());
        String destinationCode = airportCodeResolver.resolve(request.getDestination());
        log.info("Flight airport code resolution completed: originIata={}, destinationIata={}",
                originCode, destinationCode);
        requireApiKey();

        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("dep_iata", originCode);
        parameters.put("arr_iata", destinationCode);
        return get("/flights", parameters, AviationstackResponse.class);
    }

    private <T> T get(String endpoint, Map<String, Object> parameters, Class<T> responseType) {
        long startedAt = System.nanoTime();
        String requestUrl = buildSanitizedUrl(endpoint, parameters);
        log.info("Aviationstack request: method={}, url={}, queryParameters={}",
                HttpMethod.GET, requestUrl, parameters);
        try {
            return restClient.get().uri(uriBuilder -> {
                uriBuilder.path(endpoint).queryParam("access_key", apiKey);
                parameters.forEach(uriBuilder::queryParam);
                return uriBuilder.build();
            }).exchange((clientRequest, clientResponse) -> {
                int status = clientResponse.getStatusCode().value();
                String responseBody = StreamUtils.copyToString(clientResponse.getBody(), StandardCharsets.UTF_8);
                long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
                log.info("Aviationstack response: method={}, url={}, status={}, durationMs={}, body={}",
                        HttpMethod.GET, requestUrl, status, durationMs, responseBody);

                if (clientResponse.getStatusCode().isError()) {
                    throw mapError(clientResponse.getStatusCode(), responseBody);
                }
                try {
                    return objectMapper.readValue(responseBody, responseType);
                } catch (JsonProcessingException ex) {
                    log.error("Aviationstack returned an unreadable success response: url={}, body={}", requestUrl, responseBody, ex);
                    throw new FlightIntegrationException(HttpStatus.BAD_GATEWAY,
                            "Aviationstack returned an invalid response.");
                }
            });
        } catch (ResourceAccessException ex) {
            log.warn("Aviationstack request failed: method={}, url={}, durationMs={}, reason={}",
                    HttpMethod.GET, requestUrl, (System.nanoTime() - startedAt) / 1_000_000, ex.getMessage());
            throw new FlightIntegrationException(HttpStatus.GATEWAY_TIMEOUT,
                    "Aviationstack service is temporarily unavailable.");
        }
    }

    private void requireApiKey() {
        if (apiKey == null || apiKey.isBlank()) {
            log.error("Aviationstack request cannot be sent: API key is missing");
            throw new FlightIntegrationException(HttpStatus.SERVICE_UNAVAILABLE, "Flight search is not configured.");
        }
    }

    private String buildSanitizedUrl(String endpoint, Map<String, Object> parameters) {
        String query = parameters.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .reduce((left, right) -> left + "&" + right)
                .orElse("");
        return baseUrl + endpoint + (query.isBlank() ? "" : "?" + query);
    }

    private FlightIntegrationException mapError(HttpStatusCode status, String responseBody) {
        log.warn("Aviationstack provider error preserved in server logs: status={}, body={}", status.value(), responseBody);
        return switch (status.value()) {
            case 401 -> new FlightIntegrationException(HttpStatus.UNAUTHORIZED, "Invalid Aviationstack API key.");
            case 403 -> new FlightIntegrationException(HttpStatus.FORBIDDEN,
                    "Aviationstack plan does not allow this endpoint.");
            case 404 -> new FlightIntegrationException(HttpStatus.NOT_FOUND, "Aviationstack endpoint not found.");
            case 429 -> new FlightIntegrationException(HttpStatus.TOO_MANY_REQUESTS,
                    "Aviationstack rate limit exceeded.");
            default -> status.is5xxServerError()
                    ? new FlightIntegrationException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Aviationstack service is unavailable.")
                    : new FlightIntegrationException(HttpStatus.BAD_GATEWAY,
                    "Aviationstack returned an unexpected error.");
        };
    }
}
