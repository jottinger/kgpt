package com.enigmastation.kgpt.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a single completion choice in the provider response.
 */
public record ChatChoice(
        @JsonProperty("message") ChatChoiceMessage message,
        @JsonProperty("index") int index,
        @JsonProperty("finish_reason") String finishReason
) {
    @JsonCreator
    public ChatChoice {
        // record canonical constructor for Jackson
    }
}
