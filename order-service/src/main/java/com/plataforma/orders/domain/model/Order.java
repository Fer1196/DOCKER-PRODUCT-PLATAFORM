package com.plataforma.orders.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class Order {
    private UUID id;
    private UUID userId;
    private List<OrderItem> items;
    private OrderStatus status;
    private BigDecimal total;
    private LocalDateTime createdAt;

    public enum OrderStatus {
        PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
    }

    public Order() {}

    public Order(UUID id, UUID userId, List<OrderItem> items, OrderStatus status,
                 BigDecimal total, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.items = items;
        this.status = status;
        this.total = total;
        this.createdAt = createdAt;
    }

    public static Order create(UUID userId, List<OrderItem> items) {
        BigDecimal total = items.stream()
            .map(i -> i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Order(UUID.randomUUID(), userId, items, OrderStatus.PENDING, total, LocalDateTime.now());
    }

    public void cancel() {
        if (this.status == OrderStatus.SHIPPED || this.status == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot cancel an order that has been shipped or delivered");
        }
        this.status = OrderStatus.CANCELLED;
    }

    public void confirm() { this.status = OrderStatus.CONFIRMED; }
    public void ship() { this.status = OrderStatus.SHIPPED; }
    public void deliver() { this.status = OrderStatus.DELIVERED; }

    // Getters
    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public List<OrderItem> getItems() { return items; }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getTotal() { return total; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setStatus(OrderStatus status) { this.status = status; }
}
