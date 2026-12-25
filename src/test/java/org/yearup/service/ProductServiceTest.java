package org.yearup.service;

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
}
