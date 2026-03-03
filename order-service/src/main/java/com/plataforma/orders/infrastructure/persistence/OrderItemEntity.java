package com.plataforma.orders.infrastructure.persistence;

import com.plataforma.orders.domain.model.OrderItem;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "order_items")
public class OrderItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private OrderEntity order;

    @Column(name = "product_id")
    private UUID productId;

    @Column(name = "product_name")
    private String productName;

    private int quantity;

    @Column(name = "unit_price")
    private BigDecimal unitPrice;

    public static OrderItemEntity fromDomain(OrderItem item, OrderEntity order) {
        OrderItemEntity entity = new OrderItemEntity();
        entity.order = order;
        entity.productId = item.getProductId();
        entity.productName = item.getProductName();
        entity.quantity = item.getQuantity();
        entity.unitPrice = item.getUnitPrice();
        return entity;
    }

    public OrderItem toDomain() {
        return new OrderItem(productId, productName, quantity, unitPrice);
    }
}
