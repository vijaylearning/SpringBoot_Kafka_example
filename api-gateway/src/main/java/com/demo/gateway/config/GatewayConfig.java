package com.demo.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Order Service Routes
                .route("order-service", r -> r
                        .path("/api/orders/**")
                        .uri("http://localhost:8080"))

                // Inventory Service Routes
                .route("inventory-service", r -> r
                        .path("/api/inventory/**")
                        .uri("http://localhost:8081"))

                // Notification Service Routes
                .route("notification-service", r -> r
                        .path("/api/notifications/**")  
                        .uri("http://localhost:8088"))

                // Health check routes
                .route("order-health", r -> r
                        .path("/health/orders")
                        .uri("http://localhost:8080/api/orders/health"))

                .route("inventory-health", r -> r
                        .path("/health/inventory")
                        .uri("http://localhost:8081/api/inventory/health"))

                .build();
    }
}