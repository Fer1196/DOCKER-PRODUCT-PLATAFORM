package com.plataforma.products.infrastructure.persistence;

import com.plataforma.products.domain.model.Product;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "products")
public class ProductEntity {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    private int stock;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public static ProductEntity fromDomain(Product p) {
        ProductEntity e = new ProductEntity();
        e.id = p.getId();
        e.name = p.getName();
        e.description = p.getDescription();
        e.price = p.getPrice();
        e.stock = p.getStock();
        e.createdAt = p.getCreatedAt();
        return e;
    }

    public Product toDomain() {
        return new Product(id, name, description, price, stock, createdAt);
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public int getStock() { return stock; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
