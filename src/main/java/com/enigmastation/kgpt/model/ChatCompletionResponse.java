package com.enigmastation.kgpt.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Represents a chat completion response from an OpenAI-compatible endpoint.
 */
public final class ChatCompletionResponse extends BaseChatResponse {

    private final String id;
    private final String completion;
    private final long created;
    private final String model;
    private final List<ChatChoice> choices;
    private final ChatUsage usage;

    @JsonCreator
    public ChatCompletionResponse(
            @JsonProperty("id") String id,
            @JsonProperty("object") String completion,
            @JsonProperty("created") long created,
            @JsonProperty("model") String model,
            @JsonProperty("choices") List<ChatChoice> choices,
            @JsonProperty("usage") ChatUsage usage
    ) {
        this.id = id;
        this.completion = completion;
        this.created = created;
        this.model = model;
        this.choices = Collections.unmodifiableList(Objects.requireNonNullElse(choices, List.of()));
        this.usage = usage;
    }

    public String getId() {
        return id;
    }

    public String getCompletion() {
        return completion;
    }

    public long getCreated() {
        return created;
    }

    public String getModel() {
        return model;
    }

    public List<ChatChoice> getChoices() {
        return choices;
    }

    public ChatUsage getUsage() {
        return usage;
    }

    @Override
    public String first() {
        return choices.stream()
                .findFirst()
                .map(choice -> choice.message().content())
                .orElse(null);
    }

    public ChatCompletionRequest toRequest() {
        List<ChatMessage> messages = choices.stream()
                .map(choice -> new ChatMessage(choice.message().content(), choice.message().role()))
                .collect(Collectors.toList());
        return ChatCompletionRequest.builder()
                .messages(messages)
                .model(model)
                .build();
    }
}
