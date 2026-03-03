package com.plataforma.bff.dto;

import java.util.List;

public class Dtos {

    public record UserDto(String id, String name, String email, String role) {}

    public record ProductDto(String id, String name, String description, Double price, Integer stock) {}

    public record OrderDto(String id, String userId, String status, Double total,
                           List<OrderItemDto> items, String createdAt) {}

    public record OrderItemDto(String productId, String productName, Integer quantity, Double unitPrice) {}

    public record AuthPayloadDto(String token, UserDto user) {}

    public record OrderItemInputDto(String productId, Integer quantity) {}
}
