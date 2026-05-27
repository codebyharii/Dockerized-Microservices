package com.pipeline.productservice.service;

import com.pipeline.productservice.dto.ProductDTO;
import com.pipeline.productservice.exception.ProductNotFoundException;
import com.pipeline.productservice.model.Product;
import com.pipeline.productservice.repository.ProductRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    public void testGetProductById_Success() {
        Product product = Product.builder()
                .id(1L)
                .name("Laptop")
                .description("Pro Laptop")
                .price(BigDecimal.valueOf(999.99))
                .quantity(10)
                .build();

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductDTO result = productService.getProductById(1L);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("Laptop", result.getName());
        Assertions.assertEquals(BigDecimal.valueOf(999.99), result.getPrice());
    }

    @Test
    public void testGetProductById_NotFound() {
        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.empty());

        Assertions.assertThrows(ProductNotFoundException.class, () -> {
            productService.getProductById(1L);
        });
    }

    @Test
    public void testCreateProduct_Success() {
        ProductDTO inputDTO = ProductDTO.builder()
                .name("Mouse")
                .description("Wireless Mouse")
                .price(BigDecimal.valueOf(49.99))
                .quantity(100)
                .build();

        Product savedProduct = Product.builder()
                .id(1L)
                .name("Mouse")
                .description("Wireless Mouse")
                .price(BigDecimal.valueOf(49.99))
                .quantity(100)
                .build();

        Mockito.when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

        ProductDTO result = productService.createProduct(inputDTO);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(1L, result.getId());
        Assertions.assertEquals("Mouse", result.getName());
    }
}
