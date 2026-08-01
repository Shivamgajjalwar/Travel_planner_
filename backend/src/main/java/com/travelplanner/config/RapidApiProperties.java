package com.travelplanner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rapidapi")
public class RapidApiProperties {
    private String key;
    private String host;
    private String baseUrl;
    private Timeout timeout = new Timeout();
    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public Timeout getTimeout() { return timeout; }
    public void setTimeout(Timeout timeout) { this.timeout = timeout; }
    public static class Timeout {
        private long seconds = 10;
        public long getSeconds() { return seconds; }
        public void setSeconds(long seconds) { this.seconds = seconds; }
    }
}
