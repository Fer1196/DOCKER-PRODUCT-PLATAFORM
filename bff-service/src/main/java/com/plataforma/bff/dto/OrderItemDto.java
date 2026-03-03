package com.plataforma.bff.dto;

public record OrderItemDto(String productId, String productName, Integer quantity, Double unitPrice) {}
