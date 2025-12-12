# kgpt
A Java interface to ChatGPT and other OpenAI-compatible LLMs.

Usage should be pretty simple.
Create a `ChatClient` with an API key retrieved from the service in question, then use
the `query` method to retrieve an answer.

> It is absolutely necessary to use an API key. 
> This library does not support anonymous queries to LLMs.

In the simplest case, once you have a `ChatClient` instance, you can use a
`query()` call with a simple `String` to request information.

```java
ChatClient client = new ChatClient(
        ChatClientConfig.builder()
                .apiToken(System.getenv("OPENAI_API_KEY"))
                .model("gpt-4")
                .build()
);
BaseChatResponse response = client.query("What is the speed of an african laden swallow?");
String reply = response.first();
System.out.println("The LLM responded with " + (reply != null ? reply : "nothing"));
```

This automatically formats the provided `String` as a `user` message for the LLM.

Alternatively, you can pass in a series of lines, which are
converted to `ChatMessage` instances at user scope,
unless they're passed in with a different scope.
Here's an example, where the query is about an
african laden swallow (because why not), but with
commands for the LLM at `system` scope being passed in
as well:

```java
ChatClient client = new ChatClient(
        ChatClientConfig.builder()
                .apiToken(apiKey)
                .build()
);
BaseChatResponse response = client.query(
        "What is the speed of an african laden swallow",
        ChatMessage.system("Use only latin names for species"),
        ChatMessage.system("Use imperial measurements")
);
String reply = response.first();
System.out.println("The LLM responded with " + (reply != null ? reply : "nothing"));
```

If any type is passed in other than a `String`, `ChatMessage`, array, or collection,
an `IllegalArgumentException` is thrown.

This passes in a query (the question about the swallow) and instructs the system to respond only with latin names
(*not* part of the query) *and* to use imperial
measurements only.

## Targeting other LLMs

The client is not limited to OpenAI. Any provider that speaks the chat-completions API can be reached by overriding the `endpoint`, headers, or authentication behavior:

```java
ChatClientConfig config = ChatClientConfig.builder()
        .endpoint(URI.create("https://your-llm-provider/v1/chat/completions"))
        .defaultHeader("X-Api-Key", apiKey)
        .model("mistral-7b")
        .allowAnonymousRequests(true) // flip on for gateways that do not need auth
        .build();
ChatClient client = new ChatClient(config);
```

Adjust the headers or `model` string so they match your provider’s expectations.

## Exceptional conditions

1. If no credentials exist and anonymous requests are disallowed, the client returns a `NullChatResponse`.
2. If the key is invalid, or any other HTTP Exception occurs, the `query()` call throws a `com.enigmastation.kgpt.HttpException`.

## Testing

Tests assume a local Ollama instance that speaks the OpenAI chat-completions API. Export these variables (or let the defaults apply):

```bash
export OLLAMA_BASE_URL="http://localhost:11434/v1/chat/completions"
export OLLAMA_MODEL="llama3"
```

Run `./gradlew test` to execute the TestNG suite. If the endpoint is unreachable, Ollama-backed tests are skipped so CI can still validate the rest of the project.

## Deployment

> This section is for the maintainer!

Deployment is a pain. This is what worked:

```bash
export MAVEN_OPTS="--add-opens=java.base/java.util=ALL-UNNAMED --add-opens=java.base/java.lang.reflect=ALL-UNNAMED --add-opens=java.base/java.text=ALL-UNNAMED --add-opens=java.desktop/java.awt.font=ALL-UNNAMED" 
mvn -DskipTests=true clean dokka:javadocJar deploy
```
