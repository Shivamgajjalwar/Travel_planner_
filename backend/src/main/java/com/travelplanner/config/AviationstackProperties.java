package com.travelplanner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Binds the Aviationstack settings using the same nested structure as the
 * application properties: api.key, base.url, and timeout.seconds.
 */
@ConfigurationProperties(prefix = "aviationstack")
public class AviationstackProperties {

    private Api api = new Api();
    private Base base = new Base();
    private Timeout timeout = new Timeout();

    public Api getApi() {
        return api;
    }

    public void setApi(Api api) {
        this.api = api;
    }

    public Base getBase() {
        return base;
    }

    public void setBase(Base base) {
        this.base = base;
    }

    public Timeout getTimeout() {
        return timeout;
    }

    public void setTimeout(Timeout timeout) {
        this.timeout = timeout;
    }

    public static class Api {
        private String key;

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }
    }

    public static class Base {
        private String url;

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }

    public static class Timeout {
        private long seconds = 10;

        public long getSeconds() {
            return seconds;
        }

        public void setSeconds(long seconds) {
            this.seconds = seconds;
        }
    }
}
