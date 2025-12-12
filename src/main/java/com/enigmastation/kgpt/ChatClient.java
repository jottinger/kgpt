package com.enigmastation.kgpt;

import com.enigmastation.kgpt.model.BaseChatResponse;
import com.enigmastation.kgpt.model.ChatCompletionRequest;
import com.enigmastation.kgpt.model.ChatCompletionResponse;
import com.enigmastation.kgpt.model.ChatMessage;
import com.enigmastation.kgpt.model.NullChatResponse;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * HTTP client capable of interacting with OpenAI-compatible LLM endpoints using idiomatic Java 17 APIs.
 */
public final class ChatClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatClient.class);
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final ChatClientConfig config;
    private final OkHttpClient httpClient;
    private final ObjectMapper mapper;

    public ChatClient() {
        this(ChatClientConfig.builder().build(), defaultMapper());
    }

    public ChatClient(ChatClientConfig config) {
        this(config, defaultMapper());
    }

    public ChatClient(ChatClientConfig config, ObjectMapper mapper) {
        this.config = Objects.requireNonNull(config, "config");
        this.mapper = Objects.requireNonNull(mapper, "mapper");
        this.httpClient = buildHttpClient(config);
    }

    public BaseChatResponse query(String prompt) {
        Objects.requireNonNull(prompt, "prompt");
        return query(List.of(ChatMessage.user(prompt)));
    }

    public BaseChatResponse query(ChatCompletionRequest request) {
        if (!canExecute()) {
            LOGGER.debug("Client is not authorized to execute requests; returning NullChatResponse");
            return new NullChatResponse();
        }
        ChatCompletionRequest normalized = normalizeRequest(request);
        return execute(normalized);
    }

    public BaseChatResponse query(List<ChatMessage> conversation) {
        Objects.requireNonNull(conversation, "conversation");
        ChatCompletionRequest request = ChatCompletionRequest.builder()
                .messages(conversation)
                .model(config.getModel())
                .temperature(config.getTemperature())
                .build();
        return query(request);
    }

    public BaseChatResponse query(Object... messages) {
        if (messages == null || messages.length == 0) {
            throw new IllegalArgumentException("At least one message must be supplied.");
        }
        List<ChatMessage> converted = new ArrayList<>();
        for (Object candidate : messages) {
            appendMessage(converted, candidate);
        }
        return query(converted);
    }

    private BaseChatResponse execute(ChatCompletionRequest request) {
        try {
            URL url = config.getEndpoint().toURL();
            String payload = mapper.writeValueAsString(request);
            RequestBody body = RequestBody.create(payload, JSON);
            Request.Builder builder = new Request.Builder()
                    .url(url)
                    .post(body);
            for (Map.Entry<String, String> header : config.getDefaultHeaders().entrySet()) {
                builder.addHeader(header.getKey(), header.getValue());
            }
            Request httpRequest = builder.build();
            try (Response response = httpClient.newCall(httpRequest).execute()) {
                if (response.body() == null) {
                    return new NullChatResponse();
                }
                String responseBody = response.body().string();
                if (response.isSuccessful()) {
                    return mapper.readValue(responseBody, ChatCompletionResponse.class);
                }
                throw new HttpException(response.code(), response.message(), responseBody);
            }
        } catch (IOException ex) {
            throw new RuntimeException("Unable to execute chat completion request", ex);
        }
    }

    private boolean canExecute() {
        return config.isAnonymousRequestsAllowed()
                || config.getApiToken().isPresent()
                || !config.getDefaultHeaders().isEmpty();
    }

    private ChatCompletionRequest normalizeRequest(ChatCompletionRequest request) {
        ChatCompletionRequest.Builder builder = request.toBuilder();
        if (request.getModel() == null) {
            builder.model(config.getModel());
        }
        if (request.getTemperature() == null) {
            builder.temperature(config.getTemperature());
        }
        return builder.build();
    }

    private void appendMessage(List<ChatMessage> destination, Object candidate) {
        if (candidate instanceof String text) {
            destination.add(ChatMessage.user(text));
        } else if (candidate instanceof ChatMessage message) {
            destination.add(message);
        } else if (candidate instanceof Collection<?> collection) {
            for (Object value : collection) {
                appendMessage(destination, value);
            }
        } else if (candidate instanceof Object[] array) {
            for (Object value : array) {
                appendMessage(destination, value);
            }
        } else {
            throw new IllegalArgumentException("query() was passed an invalid message value: " + candidate);
        }
    }

    private static OkHttpClient buildHttpClient(ChatClientConfig config) {
        Duration callTimeout = config.getConnectTimeout().plus(config.getReadTimeout());
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(LOGGER::debug);
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        return new OkHttpClient.Builder()
                .callTimeout(callTimeout.toMillis(), TimeUnit.MILLISECONDS)
                .readTimeout(config.getReadTimeout().toMillis(), TimeUnit.MILLISECONDS)
                .connectTimeout(config.getConnectTimeout().toMillis(), TimeUnit.MILLISECONDS)
                .addInterceptor(chain -> {
                    Request request = chain.request();
                    Request userAgentRequest = request.newBuilder()
                            .removeHeader("User-Agent")
                            .addHeader("User-Agent", "kgpt-java/1.0 (+https://github.com/jottinger/kgpt)")
                            .build();
                    return chain.proceed(userAgentRequest);
                })
                .addInterceptor(loggingInterceptor)
                .build();
    }

    private static ObjectMapper defaultMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return mapper;
    }
}
