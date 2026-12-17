package com.craft.OrderService.config;

import org.springframework.boot.actuate.web.exchanges.HttpExchangeRepository;
import org.springframework.boot.actuate.web.exchanges.InMemoryHttpExchangeRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Turns on request traces ("httptrace must be enabled" in the lab document).
// Spring Boot 3 renamed httptrace to httpexchanges, and Actuator only records
// requests when this bean exists. It keeps the last 100 requests in memory.
@Configuration
public class HttpExchangesConfig {

    @Bean
    public HttpExchangeRepository httpExchangeRepository() {
        return new InMemoryHttpExchangeRepository();
    }
}
