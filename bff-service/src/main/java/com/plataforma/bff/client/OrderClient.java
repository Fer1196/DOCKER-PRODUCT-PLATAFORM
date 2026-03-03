package com.plataforma.bff.client;

import com.plataforma.bff.dto.OrderDto;
import com.plataforma.bff.dto.OrderItemInputDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class OrderClient {

    private final RestTemplate restTemplate;

    @Value("${services.order-service.url}")
    private String orderServiceUrl;

    public OrderClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public OrderDto getOrder(String id) {
        return restTemplate.getForObject(orderServiceUrl + "/api/orders/" + id, OrderDto.class);
    }

    public List<OrderDto> getOrdersByUser(String userId) {
        return restTemplate.exchange(
            orderServiceUrl + "/api/orders/user/" + userId,
            HttpMethod.GET, null,
            new ParameterizedTypeReference<List<OrderDto>>() {}
        ).getBody();
    }

    public OrderDto createOrder(String userId, List<OrderItemInputDto> items) {
        var body = Map.of("userId", userId, "items", items);
        return restTemplate.postForObject(orderServiceUrl + "/api/orders", body, OrderDto.class);
    }

    public OrderDto cancelOrder(String id) {
        return restTemplate.postForObject(orderServiceUrl + "/api/orders/" + id + "/cancel", null, OrderDto.class);
    }
}
