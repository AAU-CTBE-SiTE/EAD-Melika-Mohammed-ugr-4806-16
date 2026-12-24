package com.site.spring_ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;

    // Constructor injection: Spring passes in the auto-configured ChatClient.Builder.
    // The builder already holds the OllamaChatModel.
    public ChatService(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are a helpful assistant. Answer in at most three sentences.")
                .build();
    }

    // Sends the user's message to the model and returns the answer as text
    public String chat(String message) {
        return this.chatClient.prompt()
                .user(message)
                .call()
                .content();
    }
}
