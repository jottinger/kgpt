package com.enigmastation.kgpt;

/**
 * General HTTP exception thrown when an LLM provider responds with an error.
 */
public class HttpException extends RuntimeException {

    public HttpException(int code, String message, String body) {
        super(String.format("%d %s %s", code, message, body != null ? body : ""));
    }
}
