package com.site.spring_ai.controller;

import com.site.spring_ai.dto.ChatAnswer;
import com.site.spring_ai.dto.ChatRequest;
import com.site.spring_ai.service.ChatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/ai")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // POST http://localhost:8080/api/ai/chat
    // { "message": "What is Spring Boot?" }
    @PostMapping("/chat")
    public ChatAnswer chat(@RequestBody ChatRequest request) {
        return answer(request.message());
    }

    // Same thing from a browser:
    // GET http://localhost:8080/api/ai/chat?message=What is Spring Boot?
    @GetMapping("/chat")
    public ChatAnswer chatGet(@RequestParam("message") String message) {
        return answer(message);
    }

    private ChatAnswer answer(String message) {
        if (message == null || message.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "message is required");
        }
        try {
            return new ChatAnswer(message, this.chatService.chat(message));
        } catch (ResourceAccessException e) {
            // thrown when nothing is listening on the Ollama address
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Ollama is not running", e);
        }
    }
}
