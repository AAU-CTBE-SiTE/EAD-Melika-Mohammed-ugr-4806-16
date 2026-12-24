package com.site.spring_ai.dto;

// Body of POST /api/ai/chat
// { "message": "What is Spring Boot?" }
public record ChatRequest(String message) {
}
