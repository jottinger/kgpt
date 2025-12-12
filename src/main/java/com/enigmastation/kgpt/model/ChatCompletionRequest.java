package com.enigmastation.kgpt.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents the payload sent to an OpenAI-compatible chat completion endpoint.
 */
public final class ChatCompletionRequest {

    private final List<ChatMessage> messages;
    private final String model;
    private final Double temperature;

    @JsonCreator
    public ChatCompletionRequest(
            @JsonProperty("messages") List<ChatMessage> messages,
            @JsonProperty("model") String model,
            @JsonProperty("temperature") Double temperature
    ) {
        this.messages = Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNullElse(messages, List.of())));
        this.model = model;
        this.temperature = temperature;
    }

    private ChatCompletionRequest(Builder builder) {
        this(builder.messages, builder.model, builder.temperature);
    }

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder()
                .messages(this.messages)
                .model(this.model)
                .temperature(this.temperature);
    }

    public ChatCompletionRequest append(ChatMessage message) {
        Builder builder = toBuilder();
        builder.addMessage(message);
        return builder.build();
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public String getModel() {
        return model;
    }

    public Double getTemperature() {
        return temperature;
    }

    public static final class Builder {
        private List<ChatMessage> messages = new ArrayList<>();
        private String model;
        private Double temperature;

        public Builder messages(List<ChatMessage> messages) {
            this.messages = new ArrayList<>(Objects.requireNonNullElse(messages, List.of()));
            return this;
        }

        public Builder addMessage(ChatMessage message) {
            this.messages.add(Objects.requireNonNull(message, "message"));
            return this;
        }

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder temperature(Double temperature) {
            this.temperature = temperature;
            return this;
        }

        public ChatCompletionRequest build() {
            return new ChatCompletionRequest(this);
        }
    }
}
