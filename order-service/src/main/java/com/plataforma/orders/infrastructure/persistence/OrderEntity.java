package com.plataforma.orders.infrastructure.persistence;

import com.plataforma.orders.domain.model.Order;
import com.plataforma.orders.domain.model.OrderItem;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    private Order.OrderStatus status;

    private BigDecimal total;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItemEntity> items;

    public static OrderEntity fromDomain(Order order) {
        OrderEntity entity = new OrderEntity();
        entity.id = order.getId();
        entity.userId = order.getUserId();
        entity.status = order.getStatus();
        entity.total = order.getTotal();
        entity.createdAt = order.getCreatedAt();
        entity.items = order.getItems().stream()
            .map(i -> OrderItemEntity.fromDomain(i, entity))
            .collect(Collectors.toList());
        return entity;
    }

    public Order toDomain() {
        List<OrderItem> domainItems = items.stream()
            .map(OrderItemEntity::toDomain)
            .collect(Collectors.toList());
        return new Order(id, userId, domainItems, status, total, createdAt);
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public Order.OrderStatus getStatus() { return status; }
    public void setStatus(Order.OrderStatus status) { this.status = status; }
    public BigDecimal getTotal() { return total; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<OrderItemEntity> getItems() { return items; }
}
