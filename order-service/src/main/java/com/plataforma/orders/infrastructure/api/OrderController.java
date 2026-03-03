package com.plataforma.orders.infrastructure.api;

import com.plataforma.orders.application.usecase.OrderUseCase;
import com.plataforma.orders.domain.model.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderUseCase orderUseCase;

    public OrderController(OrderUseCase orderUseCase) {
        this.orderUseCase = orderUseCase;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@RequestBody CreateOrderRequest request) {
        List<OrderUseCase.OrderItemRequest> items = request.items().stream()
            .map(i -> new OrderUseCase.OrderItemRequest(UUID.fromString(i.productId()), i.quantity()))
            .toList();
        return ResponseEntity.ok(OrderResponse.from(
            orderUseCase.createOrder(UUID.fromString(request.userId()), items)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(OrderResponse.from(orderUseCase.findById(id)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponse>> getByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(
            orderUseCase.findByUser(userId).stream().map(OrderResponse::from).toList()
        );
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(OrderResponse.from(orderUseCase.cancelOrder(id)));
    }

    public record CreateOrderRequest(String userId, List<OrderItemInput> items) {}
    public record OrderItemInput(String productId, int quantity) {}

    public record OrderResponse(String id, String userId, String status, Double total,
                                List<ItemResponse> items, String createdAt) {
        public static OrderResponse from(Order o) {
            var items = o.getItems().stream()
                .map(i -> new ItemResponse(
                    i.getProductId().toString(), i.getProductName(),
                    i.getQuantity(), i.getUnitPrice().doubleValue()))
                .toList();
            return new OrderResponse(
                o.getId().toString(), o.getUserId().toString(),
                o.getStatus().name(), o.getTotal().doubleValue(),
                items, o.getCreatedAt().toString());
        }
    }
    public record ItemResponse(String productId, String productName, int quantity, double unitPrice) {}
}
