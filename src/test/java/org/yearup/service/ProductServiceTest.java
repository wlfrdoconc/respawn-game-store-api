package org.yearup.service;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest
{
    @Test
    void search_shouldReturnAllProducts()
    {
        // Arrange
        ProductRepository productRepository = mock(ProductRepository.class);
        ProductService productService = new ProductService(productRepository);

        Product featured = new Product();
        featured.setProductId(1);
        featured.setFeatured(true);

        Product nonFeatured = new Product();
        nonFeatured.setProductId(2);
        nonFeatured.setFeatured(false);

        when(productRepository.findAll())
                .thenReturn(List.of(featured, nonFeatured));

        // Act
        List<Product> actual = productService.search(null, null, null, null);

        // Assert
        assertEquals(2, actual.size());
        assertTrue(actual.contains(featured));
        assertTrue(actual.contains(nonFeatured));
    }

    @Test
    void update_shouldSaveStock()
    {
        // Arrange
        ProductRepository productRepository = mock(ProductRepository.class);
        ProductService productService = new ProductService(productRepository);

        Product existing = new Product();
        existing.setProductId(1);
        existing.setStock(50);

        Product updated = new Product();
        updated.setStock(100);

        when(productRepository.findById(1))
                .thenReturn(Optional.of(existing));

        when(productRepository.save(existing))
                .thenReturn(existing);

        // Act
        Product actual = productService.update(1, updated);

        // Assert
        assertEquals(100, actual.getStock());
        assertEquals(1, actual.getProductId());

        verify(productRepository).save(existing);
    }
}
