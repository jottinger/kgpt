package com.enigmastation.kgpt;

import java.net.URI;
import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Encapsulates the configuration used when creating a {@link ChatClient}, including connectivity and defaults.
 */
public final class ChatClientConfig {

    private final URI endpoint;
    private final Duration connectTimeout;
    private final Duration readTimeout;
    private final String apiToken;
    private final String model;
    private final double temperature;
    private final Map<String, String> defaultHeaders;
    private final boolean allowAnonymousRequests;

    private ChatClientConfig(Builder builder) {
        this.endpoint = builder.endpoint;
        this.connectTimeout = builder.connectTimeout;
        this.readTimeout = builder.readTimeout;
        this.apiToken = builder.apiToken;
        this.model = builder.model;
        this.temperature = builder.temperature;
        this.allowAnonymousRequests = builder.allowAnonymousRequests;

        Map<String, String> headers = new LinkedHashMap<>(builder.defaultHeaders);
        if (builder.apiToken != null && !builder.apiToken.isBlank()) {
            headers.putIfAbsent("Authorization", "Bearer " + builder.apiToken);
        }
        this.defaultHeaders = Collections.unmodifiableMap(headers);
    }

    public static Builder builder() {
        return new Builder();
    }

    public URI getEndpoint() {
        return endpoint;
    }

    public Duration getConnectTimeout() {
        return connectTimeout;
    }

    public Duration getReadTimeout() {
        return readTimeout;
    }

    public Optional<String> getApiToken() {
        return Optional.ofNullable(apiToken);
    }

    public String getModel() {
        return model;
    }

    public double getTemperature() {
        return temperature;
    }

    public Map<String, String> getDefaultHeaders() {
        return defaultHeaders;
    }

    public boolean isAnonymousRequestsAllowed() {
        return allowAnonymousRequests;
    }

    public static final class Builder {
        private URI endpoint = URI.create("https://api.openai.com/v1/chat/completions");
        private Duration connectTimeout = Duration.ofSeconds(3);
        private Duration readTimeout = Duration.ofSeconds(12);
        private String apiToken;
        private String model = "gpt-4";
        private double temperature = 0.7d;
        private final Map<String, String> defaultHeaders = new LinkedHashMap<>();
        private boolean allowAnonymousRequests;

        public Builder endpoint(URI endpoint) {
            this.endpoint = Objects.requireNonNull(endpoint, "endpoint");
            return this;
        }

        public Builder connectTimeout(Duration connectTimeout) {
            this.connectTimeout = Objects.requireNonNull(connectTimeout, "connectTimeout");
            return this;
        }

        public Builder readTimeout(Duration readTimeout) {
            this.readTimeout = Objects.requireNonNull(readTimeout, "readTimeout");
            return this;
        }

        public Builder apiToken(String apiToken) {
            this.apiToken = apiToken;
            return this;
        }

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder temperature(double temperature) {
            this.temperature = temperature;
            return this;
        }

        public Builder defaultHeader(String key, String value) {
            this.defaultHeaders.put(Objects.requireNonNull(key, "key"), Objects.requireNonNull(value, "value"));
            return this;
        }

        public Builder allowAnonymousRequests(boolean allowAnonymousRequests) {
            this.allowAnonymousRequests = allowAnonymousRequests;
            return this;
        }

        public ChatClientConfig build() {
            return new ChatClientConfig(this);
        }
    }
}
