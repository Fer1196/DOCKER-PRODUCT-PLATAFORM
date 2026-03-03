package com.plataforma.products.application.usecase;

import com.plataforma.products.domain.model.Product;
import com.plataforma.products.domain.port.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class ProductUseCase {

    private final ProductRepository productRepository;

    public ProductUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product create(String name, String description, BigDecimal price, int stock) {
        Product product = Product.create(name, description, price, stock);
        return productRepository.save(product);
    }

    public Product findById(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product update(UUID id, String name, String description, BigDecimal price, int stock) {
        Product product = findById(id);
        product.update(name, description, price, stock);
        return productRepository.save(product);
    }

    public void delete(UUID id) {
        findById(id); // ensure exists
        productRepository.deleteById(id);
    }

    public Product decreaseStock(UUID id, int quantity) {
        Product product = findById(id);
        product.decreaseStock(quantity);
        return productRepository.save(product);
    }
}
