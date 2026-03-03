package com.plataforma.products.application.usecase;

import com.plataforma.products.domain.model.Product;
import com.plataforma.products.domain.port.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductUseCaseTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductUseCase productUseCase;

    private Product mockProduct;

    @BeforeEach
    void setUp() {
        mockProduct = new Product(UUID.randomUUID(), "Laptop", "Gaming laptop",
                new BigDecimal("999.99"), 10, LocalDateTime.now());
    }

    @Test
    void create_ShouldReturnSavedProduct() {
        when(productRepository.save(any(Product.class))).thenReturn(mockProduct);

        Product result = productUseCase.create("Laptop", "Gaming laptop",
                new BigDecimal("999.99"), 10);

        assertNotNull(result);
        assertEquals("Laptop", result.getName());
        assertEquals(new BigDecimal("999.99"), result.getPrice());
    }

    @Test
    void findAll_ShouldReturnList() {
        when(productRepository.findAll()).thenReturn(List.of(mockProduct));

        var results = productUseCase.findAll();

        assertEquals(1, results.size());
    }

    @Test
    void delete_ShouldCallRepository_WhenProductExists() {
        when(productRepository.findById(mockProduct.getId())).thenReturn(Optional.of(mockProduct));

        productUseCase.delete(mockProduct.getId());

        verify(productRepository, times(1)).deleteById(mockProduct.getId());
    }

    @Test
    void decreaseStock_ShouldThrow_WhenInsufficientStock() {
        Product lowStockProduct = new Product(UUID.randomUUID(), "Item", "desc",
                BigDecimal.TEN, 2, LocalDateTime.now());
        when(productRepository.findById(lowStockProduct.getId())).thenReturn(Optional.of(lowStockProduct));

        assertThrows(IllegalStateException.class, () ->
            productUseCase.decreaseStock(lowStockProduct.getId(), 5)
        );
    }
}
