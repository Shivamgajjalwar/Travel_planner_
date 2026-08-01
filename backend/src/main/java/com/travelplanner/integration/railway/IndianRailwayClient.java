package com.travelplanner.integration.railway;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelplanner.config.RapidApiProperties;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class IndianRailwayClient {
    private static final Logger log = LoggerFactory.getLogger(IndianRailwayClient.class);
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final RapidApiProperties properties;

    public IndianRailwayClient(@Qualifier("indianRailwayRestClient") RestClient restClient, ObjectMapper objectMapper, RapidApiProperties properties) {
        this.restClient = restClient; this.objectMapper = objectMapper; this.properties = properties;
    }

    public JsonNode get(String path) { return get(path, Map.of()); }
    public JsonNode get(String path, Map<String, ?> query) {
        requireConfiguration();
        long started = System.nanoTime();
        try {
            return restClient.get().uri(builder -> { builder.path(path); query.forEach(builder::queryParam); return builder.build(); })
                    .header("x-rapidapi-key", properties.getKey()).header("x-rapidapi-host", properties.getHost())
                    .exchange((request, response) -> {
                        String body = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
                        if (response.getStatusCode().isError()) throw providerError(response.getStatusCode(), body);
                        try { return objectMapper.readTree(body); }
                        catch (Exception ex) { log.error("Indian Railway returned unreadable response for {}", path, ex); throw unavailable(); }
                    });
        } catch (ResourceAccessException ex) {
            log.error("Indian Railway request failed: path={}, reason={}", path, ex.getMessage()); throw unavailable();
        } finally { log.info("Indian Railway request completed: path={}, durationMs={}", path, (System.nanoTime()-started)/1_000_000); }
    }

    private void requireConfiguration() {
        if (properties.getKey() == null || properties.getKey().isBlank() || properties.getHost() == null || properties.getHost().isBlank()) {
            log.error("Indian Railway integration is not configured");
            throw new IndianRailwayIntegrationException(HttpStatus.SERVICE_UNAVAILABLE, "Unable to retrieve live train data.");
        }
    }
    private IndianRailwayIntegrationException providerError(HttpStatusCode status, String body) {
        log.error("Indian Railway provider error: status={}, body={}", status.value(), body);
        return new IndianRailwayIntegrationException(status.value() == 429 ? HttpStatus.TOO_MANY_REQUESTS : HttpStatus.BAD_GATEWAY, "Unable to retrieve live train data.");
    }
    private IndianRailwayIntegrationException unavailable() { return new IndianRailwayIntegrationException(HttpStatus.BAD_GATEWAY, "Unable to retrieve live train data."); }
}
