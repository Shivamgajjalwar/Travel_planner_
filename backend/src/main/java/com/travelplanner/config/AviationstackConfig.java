package com.travelplanner.config;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(AviationstackProperties.class)
public class AviationstackConfig {
    private static final Logger log = LoggerFactory.getLogger(AviationstackConfig.class);

    @Bean("aviationstackRestClient")
    public RestClient aviationstackRestClient(AviationstackProperties properties) {
        String baseUrl = properties.getBase().getUrl();
        long timeoutSeconds = properties.getTimeout().getSeconds();
        boolean apiKeyConfigured = properties.getApi().getKey() != null
                && !properties.getApi().getKey().isBlank();

        log.info("Aviationstack configuration loaded: API key configured={}, base URL configured={}, timeout seconds={}",
                apiKeyConfigured, baseUrl, timeoutSeconds);
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(timeoutSeconds));
        requestFactory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));

        return RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory).build();
    }
}
