package com.enigmastation.kgpt.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Message payload returned for each choice in a completion.
 */
public record ChatChoiceMessage(
        @JsonProperty("content") String content,
        @JsonProperty("role") String role
) {
    @JsonCreator
    public ChatChoiceMessage {
        // record canonical constructor for Jackson
    }
}
