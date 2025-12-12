package com.enigmastation.kgpt.model;

/**
 * Base type for chat responses so callers can ask for simple helpers regardless of the response type.
 */
public class BaseChatResponse {

    /**
     * @return the first completion choice content, or {@code null} if no choices exist.
     */
    public String first() {
        return null;
    }
}
