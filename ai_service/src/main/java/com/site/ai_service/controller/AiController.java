package com.site.ai_service.controller;

import com.site.ai_service.dto.AnswerResponse;
import com.site.ai_service.dto.QuestionRequest;
import com.site.ai_service.entity.CustomerOrder;
import com.site.ai_service.service.AiQaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiQaService aiQaService;

    public AiController(AiQaService aiQaService) {
        this.aiQaService = aiQaService;
    }

    // ask the AI a question
    // POST http://localhost:8080/api/ai/ask   (through the API Gateway)
    // { "question": "How many orders does customer 101 order?" }
    @PostMapping("/ask")
    public AnswerResponse ask(@RequestBody QuestionRequest request) {
        return answer(request == null ? null : request.question());
    }

    // same, but the question goes in the URL (easy to try in a browser)
    // GET http://localhost:8080/api/ai/ask?question=Who orders what?
    @GetMapping("/ask")
    public AnswerResponse askGet(@RequestParam("question") String question) {
        return answer(question);
    }

    // the dataset rows stored in ai_db
    // GET http://localhost:8080/api/ai/orders
    @GetMapping("/orders")
    public List<CustomerOrder> getAllOrders() {
        return this.aiQaService.getAllOrders();
    }

    // one customer's rows (to check the AI's answer)
    // GET http://localhost:8080/api/ai/orders/customer/{customerId}
    @GetMapping("/orders/customer/{customerId}")
    public List<CustomerOrder> getOrdersByCustomerId(@PathVariable("customerId") Long customerId) {
        return this.aiQaService.getOrdersByCustomerId(customerId);
    }

    // the exact text the AI gets as its data
    // GET http://localhost:8080/api/ai/context
    @GetMapping(value = "/context", produces = MediaType.TEXT_PLAIN_VALUE)
    public String getContext() {
        return this.aiQaService.buildOrdersData();
    }

    private AnswerResponse answer(String question) {
        if (question == null || question.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Send a question, e.g. { \"question\": \"Who orders what?\" }");
        }
        String cleanQuestion = question.trim();
        String answer = this.aiQaService.ask(cleanQuestion);
        return new AnswerResponse(cleanQuestion, answer, this.aiQaService.getModel());
    }
}
