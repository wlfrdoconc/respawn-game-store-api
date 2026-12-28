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

        ShoppingCartService service = new ShoppingCartService(repository, productService);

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

        ShoppingCartService service = new ShoppingCartService(repository, productService);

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
        assertEquals(new BigDecimal("79.98"), result.get(15).getLineTotal());
        assertEquals(new BigDecimal("79.98"), result.getTotal());

        verify(repository).findByUserId(1);
        verify(productService).getById(15);
    }

    @Test
    void getByUserId_shouldKeepUserCartsSeparate()
    {
        // Arrange
        ShoppingCartRepository repository = mock(ShoppingCartRepository.class);
        ProductService productService = mock(ProductService.class);

        ShoppingCartService service = new ShoppingCartService(repository, productService);

        CartItem firstItem = new CartItem();
        firstItem.setUserId(1);
        firstItem.setProductId(15);
        firstItem.setQuantity(2);

        CartItem secondItem = new CartItem();
        secondItem.setUserId(2);
        secondItem.setProductId(20);
        secondItem.setQuantity(1);

        Product firstProduct = mock(Product.class);
        Product secondProduct = mock(Product.class);

        when(firstProduct.getProductId()).thenReturn(15);
        when(secondProduct.getProductId()).thenReturn(20);

        when(repository.findByUserId(1)).thenReturn(List.of(firstItem));
        when(repository.findByUserId(2)).thenReturn(List.of(secondItem));

        when(productService.getById(15)).thenReturn(firstProduct);
        when(productService.getById(20)).thenReturn(secondProduct);

        // Act
        ShoppingCart firstCart = service.getByUserId(1);
        ShoppingCart secondCart = service.getByUserId(2);

        // Assert
        assertEquals(1, firstCart.getItems().size());
        assertEquals(1, secondCart.getItems().size());

        assertTrue(firstCart.contains(15));
        assertFalse(firstCart.contains(20));

        assertTrue(secondCart.contains(20));
        assertFalse(secondCart.contains(15));

        verify(repository).findByUserId(1);
        verify(repository).findByUserId(2);
    }
}