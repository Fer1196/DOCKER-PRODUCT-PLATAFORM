package com.plataforma.bff.client;

import com.plataforma.bff.dto.ProductDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class ProductClient {

    private final RestTemplate restTemplate;

    @Value("${services.product-service.url}")
    private String productServiceUrl;

    public ProductClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<ProductDto> getAllProducts() {
        return restTemplate.exchange(
            productServiceUrl + "/api/products",
            HttpMethod.GET, null,
            new ParameterizedTypeReference<List<ProductDto>>() {}
        ).getBody();
    }

    public ProductDto getProduct(String id) {
        return restTemplate.getForObject(productServiceUrl + "/api/products/" + id, ProductDto.class);
    }

    public ProductDto createProduct(String name, String description, Double price, Integer stock) {
        Map<String, Object> body = Map.of("name", name, "description", description, "price", price, "stock", stock);
        return restTemplate.postForObject(productServiceUrl + "/api/products", body, ProductDto.class);
    }

    public ProductDto updateProduct(String id, String name, String description, Double price, Integer stock) {
        Map<String, Object> body = Map.of("name", name, "description", description, "price", price, "stock", stock);
        restTemplate.put(productServiceUrl + "/api/products/" + id, body);
        return getProduct(id);
    }

    public void deleteProduct(String id) {
        restTemplate.delete(productServiceUrl + "/api/products/" + id);
    }
}
