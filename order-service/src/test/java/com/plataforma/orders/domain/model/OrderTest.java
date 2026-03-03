package com.plataforma.orders.domain.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private Order createTestOrder(int stock) {
        List<OrderItem> items = List.of(
            new OrderItem(UUID.randomUUID(), "Laptop", 2, new BigDecimal("999.99"))
        );
        return Order.create(UUID.randomUUID(), items);
    }

    @Test
    void create_ShouldCalculateTotal() {
        List<OrderItem> items = List.of(
            new OrderItem(UUID.randomUUID(), "Laptop", 2, new BigDecimal("100.00")),
            new OrderItem(UUID.randomUUID(), "Mouse", 1, new BigDecimal("25.50"))
        );
        Order order = Order.create(UUID.randomUUID(), items);

        assertEquals(new BigDecimal("225.50"), order.getTotal());
        assertEquals(Order.OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void cancel_ShouldSetCancelledStatus_WhenPending() {
        Order order = createTestOrder(10);
        order.cancel();
        assertEquals(Order.OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void cancel_ShouldThrow_WhenOrderIsShipped() {
        Order order = createTestOrder(10);
        order.confirm();
        order.ship();

        assertThrows(IllegalStateException.class, order::cancel);
    }

    @Test
    void statusTransitions_ShouldWorkCorrectly() {
        Order order = createTestOrder(10);
        assertEquals(Order.OrderStatus.PENDING, order.getStatus());

        order.confirm();
        assertEquals(Order.OrderStatus.CONFIRMED, order.getStatus());

        order.ship();
        assertEquals(Order.OrderStatus.SHIPPED, order.getStatus());

        order.deliver();
        assertEquals(Order.OrderStatus.DELIVERED, order.getStatus());
    }
}
