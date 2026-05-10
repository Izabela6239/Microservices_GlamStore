package com.example.app.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @Bean
    RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("identity", route -> route
                        .path("/api/auth/**", "/api/users/**")
                        .uri("http://localhost:8081"))
                .route("catalog", route -> route
                        .path("/api/catalog/**", "/api/manager/catalog/**")
                        .uri("http://localhost:8082"))
                .route("inventory", route -> route
                        .path("/api/inventory/**", "/api/manager/inventory/**")
                        .uri("http://localhost:8083"))
                .route("sales", route -> route
                        .path("/api/sales/**")
                        .uri("http://localhost:8084"))
                .build();
    }
}
