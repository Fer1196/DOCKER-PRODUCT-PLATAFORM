package com.plataforma.bff.resolver;

import com.plataforma.bff.client.OrderClient;
import com.plataforma.bff.client.ProductClient;
import com.plataforma.bff.client.UserClient;
import com.plataforma.bff.dto.*;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class BffResolver {

    private final UserClient userClient;
    private final ProductClient productClient;
    private final OrderClient orderClient;

    public BffResolver(UserClient userClient, ProductClient productClient, OrderClient orderClient) {
        this.userClient = userClient;
        this.productClient = productClient;
        this.orderClient = orderClient;
    }

    // ─── Queries ───────────────────────────────────────────────
    @QueryMapping
    public UserDto user(@Argument String id) {
        return userClient.getUser(id);
    }

    @QueryMapping
    public List<ProductDto> products() {
        return productClient.getAllProducts();
    }

    @QueryMapping
    public ProductDto product(@Argument String id) {
        return productClient.getProduct(id);
    }

    @QueryMapping
    public OrderDto order(@Argument String id) {
        return orderClient.getOrder(id);
    }

    @QueryMapping
    public List<OrderDto> ordersByUser(@Argument String userId) {
        return orderClient.getOrdersByUser(userId);
    }

    // ─── Mutations ─────────────────────────────────────────────
    @MutationMapping
    public AuthPayloadDto register(@Argument String name, @Argument String email, @Argument String password) {
        return userClient.register(name, email, password);
    }

    @MutationMapping
    public AuthPayloadDto login(@Argument String email, @Argument String password) {
        return userClient.login(email, password);
    }

    @MutationMapping
    public ProductDto createProduct(@Argument String name, @Argument String description,
                                    @Argument Double price, @Argument Integer stock) {
        return productClient.createProduct(name, description, price, stock);
    }

    @MutationMapping
    public ProductDto updateProduct(@Argument String id, @Argument String name,
                                    @Argument String description, @Argument Double price, @Argument Integer stock) {
        return productClient.updateProduct(id, name, description, price, stock);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument String id) {
        productClient.deleteProduct(id);
        return true;
    }

    @MutationMapping
    public OrderDto createOrder(@Argument String userId, @Argument List<OrderItemInputDto> items) {
        return orderClient.createOrder(userId, items);
    }

    @MutationMapping
    public OrderDto cancelOrder(@Argument String id) {
        return orderClient.cancelOrder(id);
    }
}
