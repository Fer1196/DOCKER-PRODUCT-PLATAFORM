package com.plataforma.orders.infrastructure.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class ProductClient {

    private final RestTemplate restTemplate;

    @Value("${services.product-service.url}")
    private String productServiceUrl;

    public ProductClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public ProductDto getProduct(UUID productId) {
        try {
            return restTemplate.getForObject(
                productServiceUrl + "/api/products/" + productId,
                ProductDto.class
            );
        } catch (Exception e) {
            throw new RuntimeException("Product not found: " + productId);
        }
    }

    public void decreaseStock(UUID productId, int quantity) {
        try {
            restTemplate.postForObject(
                productServiceUrl + "/api/products/" + productId + "/decrease-stock?quantity=" + quantity,
                null,
                ProductDto.class
            );
        } catch (Exception e) {
            throw new RuntimeException("Error decreasing stock: " + e.getMessage());
        }
    }

    public record ProductDto(UUID id, String name, String description, BigDecimal price, int stock) {
        public boolean hasStock(int quantity) {
            return this.stock >= quantity;
        }
    }
}
