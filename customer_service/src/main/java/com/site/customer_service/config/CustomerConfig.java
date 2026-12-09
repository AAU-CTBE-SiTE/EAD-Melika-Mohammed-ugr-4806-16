package com.site.customer_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class CustomerConfig {

    // Lab 10: @LoadBalanced lets RestClient use a SERVICE NAME instead of host:port.
    // "http://order-service" is looked up in Eureka and turned into the real address
    // (Lab 9 hard-coded http://localhost:9090 here).
    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    // RestClient pointing at order-service. The base URL comes from the Config Server
    // (config-repo/customer-service.yml -> order-service.base-url).
    @Bean
    public RestClient restClient(RestClient.Builder loadBalancedRestClientBuilder,
                                 @Value("${order-service.base-url:http://order-service}") String orderServiceUrl) {
        return loadBalancedRestClientBuilder
                .baseUrl(orderServiceUrl)
                .build();
    }
}
