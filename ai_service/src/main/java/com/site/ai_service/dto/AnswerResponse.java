package com.site.ai_service.dto;

// What /api/ai/ask sends back: the question, the AI's answer and which Ollama model answered
public record AnswerResponse(
        String question,
        String answer,
        String model
) {
}
