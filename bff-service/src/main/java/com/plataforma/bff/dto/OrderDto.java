package com.plataforma.bff.dto;

import java.util.List;

public record OrderDto(String id, String userId, String status, Double total,
                       List<OrderItemDto> items, String createdAt) {}
