package com.site.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// No Java routes here: the routes come from config-repo/api-gateway.yml (Config Server).
// Every request goes to http://localhost:8080/api/... and the gateway forwards it
// to the right service, finding the service's address in Eureka (lb://service-name).
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

}
