package com.site.customer_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class CustomerConfig {

    // RestClient bean pointing at OrderService (port 8081 in Lab 11, was 9090 in Lab 9).
    // Spring creates it once and injects it into CustomerController.
    @Bean
    public RestClient restClient() {
        return RestClient.builder()
                .baseUrl("http://localhost:8081")
                .build();
    }
}
