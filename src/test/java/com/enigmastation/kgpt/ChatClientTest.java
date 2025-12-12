package com.enigmastation.kgpt;

import com.enigmastation.kgpt.model.BaseChatResponse;
import com.enigmastation.kgpt.model.ChatMessage;
import com.enigmastation.kgpt.model.NullChatResponse;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.time.Duration;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

public class ChatClientTest {

    private static final URI OLLAMA_ENDPOINT = URI.create(
            System.getenv().getOrDefault("OLLAMA_BASE_URL", "http://localhost:11434/v1/chat/completions")
    );

    private static final String OLLAMA_MODEL = System.getenv().getOrDefault("OLLAMA_MODEL", "gpt-oss:20b");

    @Test
    public void queryReturnsNullWhenAnonymousDisallowed() {
        ChatClient client = new ChatClient(
                ChatClientConfig.builder()
                        .allowAnonymousRequests(false)
                        .build()
        );
        BaseChatResponse response = client.query("This should not go over the wire.");
        assertTrue(response instanceof NullChatResponse, "Expected a NullChatResponse when anonymous access is disabled.");
    }

    @Test
    public void runSimplePromptAgainstOllama() {
        ensureOllamaOnline();
        ChatClient client = newOllamaClient(Duration.ofSeconds(5), Duration.ofSeconds(30));
        BaseChatResponse response = client.query("Respond with a one-word greeting.");
        String reply = response.first();
        assertNotNull(reply, "Expected a response body from Ollama.");
        assertFalse(reply.isBlank(), "Response should not be blank.");
    }

    @Test
    public void runConversationWithSystemPrompts() {
        ensureOllamaOnline();
        ChatClient client = newOllamaClient(Duration.ofSeconds(5), Duration.ofSeconds(30));
        BaseChatResponse response = client.query(
                "State today's date in ISO8601.",
                ChatMessage.system("Respond in JSON with field named 'date'."),
                ChatMessage.system("Do not add commentary.")
        );
        String reply = response.first();
        assertNotNull(reply, "Expected a JSON payload.");
        assertTrue(reply.contains("date"), "System prompts should influence reply format.");
    }

    @Test
    public void runSubstantivePromptAgainstOllama() {
        ensureOllamaOnline();
        ChatClient client = newOllamaClient(Duration.ofSeconds(5), Duration.ofSeconds(30));
        BaseChatResponse response = client.query(
                "Explain the difference between stacks and queues in computer science.",
                ChatMessage.system("Respond with a JSON object that has keys 'stack' and 'queue'."),
                ChatMessage.system("Each value should be a single sentence description.")
        );
        String reply = response.first();
        System.out.println("reply:" +reply);
        assertNotNull(reply, "Expected a substantive explanation.");
        String normalized = reply.toLowerCase();
        assertTrue(normalized.contains("stack"), "Response should mention 'stack': " + reply);
        assertTrue(normalized.contains("queue"), "Response should mention 'queue': " + reply);
    }

    private static void ensureOllamaOnline() {
        if (!isEndpointReachable(OLLAMA_ENDPOINT)) {
            throw new SkipException("Skipping Ollama-backed test. Endpoint not reachable: " + OLLAMA_ENDPOINT);
        }
        System.out.println("Ollama is online.");
    }

    private static boolean isEndpointReachable(URI endpoint) {
        String host = endpoint.getHost();
        int port = endpoint.getPort();
        if (port == -1) {
            port = "https".equalsIgnoreCase(endpoint.getScheme()) ? 443 : 80;
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 1000);
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    private static ChatClient newOllamaClient(Duration connectTimeout, Duration readTimeout) {
        return new ChatClient(
                ChatClientConfig.builder()
                        .endpoint(OLLAMA_ENDPOINT)
                        .model(OLLAMA_MODEL)
                        .allowAnonymousRequests(true)
                        .connectTimeout(connectTimeout)
                        .readTimeout(readTimeout)
                        .build()
        );
    }
}
