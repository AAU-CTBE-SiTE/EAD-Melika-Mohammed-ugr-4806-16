# Lab 12: Spring AI

A Spring Boot app that sends a message to a language model running on this computer and returns the answer. The model is `llama3.2`, run by Ollama.

```
Postman ──► ChatController ──► ChatService ──► ChatClient ──► OllamaChatModel ──► Ollama :11434
            /api/ai/chat                                       (a ChatModel)       llama3.2
```

Versions: Spring Boot 3.5.7, Spring AI 1.1.1, Java 17 or newer.

## 1. Test Ollama without Spring

```powershell
ollama pull llama3.2
ollama list
ollama run llama3.2 "What is Spring Boot? Answer in one sentence."
```

Ollama also has its own REST API, which is what Spring AI calls. In PowerShell:

```powershell
$body = '{"model":"llama3.2","prompt":"What is Spring Boot?","stream":false}'
Invoke-RestMethod http://localhost:11434/api/generate -Method Post -ContentType "application/json" -Body $body
```

The answer is in the `response` field.

## 2. The Spring Boot project

`pom.xml` has two dependencies: `spring-boot-starter-web` for the REST endpoint and `spring-ai-starter-model-ollama` for the AI part. The settings are in `application.properties`:

```properties
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=llama3.2
```

To run it, start Ollama and then `SpringAiApplication`.

## 3. The main ideas

### ChatModel

`ChatModel` is a Spring AI interface for any chat model. Its main method is `ChatResponse call(Prompt prompt)`: a prompt goes in and a response comes out. Code written against it does not depend on one company's model.

### OllamaChatModel

`OllamaChatModel` is the class that implements `ChatModel` for Ollama. It turns the prompt into an HTTP request to Ollama's `/api/chat` and turns the reply into a `ChatResponse`. Other providers have their own class, such as `OpenAiChatModel`.

### ChatClient

`ChatClient` is a simpler API on top of a `ChatModel`. The request is written as a chain of calls:

```java
chatClient.prompt().user(message).call().content();
```

It can also hold defaults, such as the system message in `ChatService`. The `ChatModel` still does the talking to Ollama.

| | ChatModel | OllamaChatModel | ChatClient |
|---|---|---|---|
| What it is | interface | class that implements ChatModel | API that uses a ChatModel |
| Knows about Ollama | no | yes | no |
| Used in our code | no | no, Spring creates it | yes, in `ChatService` |

### Spring Boot auto-configuration

There is no `new OllamaChatModel(...)` in this project. At startup, Spring Boot looks at the libraries in the project and the properties, then creates the beans they need:

1. `OllamaApiAutoConfiguration` creates `OllamaApi`, the HTTP client, using `spring.ai.ollama.base-url`.
2. `OllamaChatAutoConfiguration` creates `OllamaChatModel`, using the `spring.ai.ollama.chat.options.*` properties.
3. `ChatClientAutoConfiguration` creates `ChatClient.Builder` with that model inside.

These classes use conditions. `@ConditionalOnClass` means "only if this library is present". `@ConditionalOnMissingBean` means "only if the developer has not made their own", so our own bean would replace the default one.

To see this happen, add `debug=true` to `application.properties`, restart, and search the console for `OllamaChatAutoConfiguration`.

## 4. The service

```java
public ChatService(ChatClient.Builder builder) {
    this.chatClient = builder
            .defaultSystem("You are a helpful assistant. Answer in at most three sentences.")
            .build();
}
```

This is constructor injection. Spring sees that `ChatService` needs a `ChatClient.Builder` and passes it in. `@Autowired` is not needed when a class has one constructor. The field can be `final`, and the class cannot be created without what it needs.

Spring provides the builder and not a finished `ChatClient`, so each service can set its own defaults. Each class that asks for a builder gets a new one.

## 5. The REST endpoint

| Method | URL | Input |
|---|---|---|
| POST | `/api/ai/chat` | JSON body `{ "message": "What is dependency injection?" }` |
| GET | `/api/ai/chat?message=...` | message in the URL |

The response has this shape:

```json
{ "message": "the question", "answer": "the model's answer" }
```

An empty message returns 400. If Ollama is not running, the endpoint returns 503.

Test it in Postman by importing `lab12.postman_collection.json`, or in PowerShell:

```powershell
$body = '{"message":"What is dependency injection?"}'
Invoke-RestMethod http://localhost:8080/api/ai/chat -Method Post -ContentType "application/json" -Body $body
```

or with curl:

```powershell
curl.exe "http://localhost:8080/api/ai/chat?message=What%20is%20Spring%20Boot"
```

The first answer is slow because Ollama has to load the model into memory.

## If something goes wrong

- **Port 8080 was already in use:** an app from an earlier lab is still running. Stop it in IntelliJ.
- **503 from the endpoint:** open the Ollama app and check that http://localhost:11434 says "Ollama is running".
- **500, and the console says the model was not found:** run `ollama pull llama3.2`.
