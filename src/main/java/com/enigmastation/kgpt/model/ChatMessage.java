package com.enigmastation.kgpt.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Represents a single chat message with a specific role such as user, system, or assistant.
 */
public final class ChatMessage {

    private final String content;
    private final String role;

    @JsonCreator
    public ChatMessage(
            @JsonProperty("content") String content,
            @JsonProperty("role") String role
    ) {
        this.content = Objects.requireNonNull(content, "content");
        this.role = Objects.requireNonNull(role, "role");
    }

    public String getContent() {
        return content;
    }

    public String getRole() {
        return role;
    }

    public static ChatMessage user(String content) {
        return new ChatMessage(content, "user");
    }

    public static ChatMessage system(String content) {
        return new ChatMessage(content, "system");
    }

    public static ChatMessage assistant(String content) {
        return new ChatMessage(content, "assistant");
    }

    @Override
    public String toString() {
        return "ChatMessage{" +
                "content='" + content + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
