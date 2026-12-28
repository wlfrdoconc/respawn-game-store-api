package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.repository.ShoppingCartRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShoppingCartServiceTest
{
    @Test
    void getByUserId_shouldReturnEmptyCart()
    {
        // Arrange
        ShoppingCartRepository repository = mock(ShoppingCartRepository.class);
        ProductService productService = mock(ProductService.class);

        ShoppingCartService service =
                new ShoppingCartService(repository, productService);

        when(repository.findByUserId(1)).thenReturn(List.of());

        // Act
        ShoppingCart result = service.getByUserId(1);

        // Assert
        assertNotNull(result);
        assertTrue(result.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, result.getTotal());

        verify(repository).findByUserId(1);
        verifyNoInteractions(productService);
    }

    @Test
    void getByUserId_shouldReturnPopulatedCart()
    {
        // Arrange
        ShoppingCartRepository repository = mock(ShoppingCartRepository.class);
        ProductService productService = mock(ProductService.class);

        ShoppingCartService service =
                new ShoppingCartService(repository, productService);

        CartItem cartItem = new CartItem();
        cartItem.setUserId(1);
        cartItem.setProductId(15);
        cartItem.setQuantity(2);

        Product product = mock(Product.class);

        when(product.getProductId()).thenReturn(15);
        when(product.getPrice()).thenReturn(new BigDecimal("39.99"));

        when(repository.findByUserId(1)).thenReturn(List.of(cartItem));
        when(productService.getById(15)).thenReturn(product);

        // Act
        ShoppingCart result = service.getByUserId(1);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertTrue(result.contains(15));
        assertEquals(2, result.get(15).getQuantity());
        assertEquals(new BigDecimal("79.98"), result.getTotal());

        verify(repository).findByUserId(1);
        verify(productService).getById(15);
    }
}