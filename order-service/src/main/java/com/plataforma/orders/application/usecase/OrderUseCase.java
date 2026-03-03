package com.plataforma.orders.application.usecase;

import com.plataforma.orders.domain.model.Order;
import com.plataforma.orders.domain.model.OrderItem;
import com.plataforma.orders.domain.port.OrderRepository;
import com.plataforma.orders.infrastructure.client.ProductClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderUseCase {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    public OrderUseCase(OrderRepository orderRepository, ProductClient productClient) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
    }

    public Order createOrder(UUID userId, List<OrderItemRequest> itemRequests) {
        List<OrderItem> items = new ArrayList<>();

        for (OrderItemRequest req : itemRequests) {
            ProductClient.ProductDto product = productClient.getProduct(req.productId());

            if (product == null) {
                throw new IllegalArgumentException("Product not found: " + req.productId());
            }

            if (!product.hasStock(req.quantity())) {
                throw new IllegalArgumentException("Insufficient stock for: " + product.name());
            }

            productClient.decreaseStock(req.productId(), req.quantity());

            items.add(new OrderItem(
                req.productId(),
                product.name(),
                req.quantity(),
                product.price()
            ));
        }

        Order order = Order.create(userId, items);
        return orderRepository.save(order);
    }

    public Order findById(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
    }

    public List<Order> findByUser(UUID userId) {
        return orderRepository.findByUserId(userId);
    }

    public Order cancelOrder(UUID id) {
        Order order = findById(id);
        order.cancel();
        return orderRepository.save(order);
    }

    public record OrderItemRequest(UUID productId, int quantity) {}
}
