package com.site.ai_service.dto;

// Body of POST /api/ai/ask
// { "question": "How many orders does customer 101 order?" }
public record QuestionRequest(String question) {
}
