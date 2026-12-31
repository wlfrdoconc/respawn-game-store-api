package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.repository.ShoppingCartRepository;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;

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

    // Issue #6: Add a new product to the shopping cart
    @Test
    void addProduct_shouldAddNewProduct() {
        // Arrange
        ShoppingCartRepository repository = mock(ShoppingCartRepository.class);
        ProductService productService = mock(ProductService.class);

        ShoppingCartService service = new ShoppingCartService(repository, productService);

        Product product = mock(Product.class);
        List<CartItem> cartItems = new ArrayList<>();

        when(product.getProductId()).thenReturn(15);
        when(product.getPrice()).thenReturn(new BigDecimal("39.99"));

        when(productService.getById(15)).thenReturn(product);
        when(repository.findByUserIdAndProductId(1, 15)).thenReturn(null);
        when(repository.findByUserId(1)).thenReturn(cartItems);

        // Simulate saving the new cart item to the database
        doAnswer(invocation -> {
            CartItem item = invocation.getArgument(0);
            cartItems.add(item);
            return item;
        }).when(repository).save(any(CartItem.class));

        // Act
        ShoppingCart result = service.addProduct(1, 15);

        // Assert
        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);

        verify(repository).save(captor.capture());

        CartItem savedItem = captor.getValue();

        assertEquals(1, savedItem.getUserId());
        assertEquals(15, savedItem.getProductId());
        assertEquals(1, savedItem.getQuantity());

        assertTrue(result.contains(15));
        assertEquals(1, result.get(15).getQuantity());
        assertEquals(new BigDecimal("39.99"), result.getTotal());
    }

    // Issue #6: Increment an existing product's quantity
    @Test
    void addProduct_shouldIncrementExistingQuantity()
    {
        // Arrange
        ShoppingCartRepository repository = mock(ShoppingCartRepository.class);
        ProductService productService = mock(ProductService.class);

        ShoppingCartService service = new ShoppingCartService(repository, productService);

        CartItem existingItem = new CartItem();
        existingItem.setUserId(1);
        existingItem.setProductId(15);
        existingItem.setQuantity(2);

        Product product = mock(Product.class);

        when(product.getProductId()).thenReturn(15);
        when(product.getPrice()).thenReturn(new BigDecimal("39.99"));

        when(productService.getById(15)).thenReturn(product);
        when(repository.findByUserIdAndProductId(1, 15))
                .thenReturn(existingItem);
        when(repository.findByUserId(1))
                .thenReturn(List.of(existingItem));

        // Act
        ShoppingCart result = service.addProduct(1, 15);

        // Assert
        assertEquals(3, existingItem.getQuantity());
        assertEquals(1, result.getItems().size());
        assertEquals(3, result.get(15).getQuantity());
        assertEquals(new BigDecimal("119.97"), result.getTotal());

        verify(repository).save(existingItem);
    }

    // Issue #6: Reject a nonexistent product
    @Test
    void addProduct_shouldThrowExceptionWhenProductNotFound()
    {
        // Arrange
        ShoppingCartRepository repository = mock(ShoppingCartRepository.class);
        ProductService productService = mock(ProductService.class);

        ShoppingCartService service = new ShoppingCartService(repository, productService);

        when(productService.getById(999)).thenReturn(null);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.addProduct(1, 999)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(productService).getById(999);
        verifyNoInteractions(repository);
    }

    // Issue #7: Replace the existing product quantity
    @Test
    void updateQuantity_shouldReplaceExistingQuantity()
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

        when(repository.findByUserIdAndProductId(1, 15))
                .thenReturn(cartItem);

        when(repository.findByUserId(1))
                .thenReturn(List.of(cartItem));

        when(productService.getById(15)).thenReturn(product);

        // Act
        ShoppingCart result = service.updateQuantity(1, 15, 5);

        // Assert
        assertEquals(5, cartItem.getQuantity());
        assertEquals(5, result.get(15).getQuantity());
        assertEquals(new BigDecimal("199.95"), result.getTotal());

        verify(repository).save(cartItem);
    }

    // Issue #7: Reject zero quantity
    @Test
    void updateQuantity_shouldRejectZeroQuantity()
    {
        // Arrange
        ShoppingCartRepository repository = mock(ShoppingCartRepository.class);
        ProductService productService = mock(ProductService.class);

        ShoppingCartService service =
                new ShoppingCartService(repository, productService);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateQuantity(1, 15, 0)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verifyNoInteractions(repository);
    }

    // Issue #7: Reject negative quantity
    @Test
    void updateQuantity_shouldRejectNegativeQuantity()
    {
        // Arrange
        ShoppingCartRepository repository = mock(ShoppingCartRepository.class);
        ProductService productService = mock(ProductService.class);

        ShoppingCartService service =
                new ShoppingCartService(repository, productService);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateQuantity(1, 15, -1)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verifyNoInteractions(repository);
    }

    // Issue #7: Reject a product that is not in the user's cart
    @Test
    void updateQuantity_shouldRejectMissingCartItem()
    {
        // Arrange
        ShoppingCartRepository repository = mock(ShoppingCartRepository.class);
        ProductService productService = mock(ProductService.class);

        ShoppingCartService service =
                new ShoppingCartService(repository, productService);

        when(repository.findByUserIdAndProductId(1, 999))
                .thenReturn(null);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateQuantity(1, 999, 5)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(repository).findByUserIdAndProductId(1, 999);
        verify(repository, never()).save(any(CartItem.class));
    }

    // Issue #7: Verify user isolation when updating quantities
    @Test
    void updateQuantity_shouldKeepUserCartsSeparate()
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
        secondItem.setProductId(15);
        secondItem.setQuantity(3);

        Product product = mock(Product.class);

        when(product.getProductId()).thenReturn(15);
        when(product.getPrice()).thenReturn(new BigDecimal("39.99"));

        when(repository.findByUserIdAndProductId(1, 15))
                .thenReturn(firstItem);

        when(repository.findByUserId(1))
                .thenReturn(List.of(firstItem));

        when(repository.findByUserId(2))
                .thenReturn(List.of(secondItem));

        when(productService.getById(15)).thenReturn(product);

        // Act
        ShoppingCart firstCart = service.updateQuantity(1, 15, 5);
        ShoppingCart secondCart = service.getByUserId(2);

        // Assert
        assertEquals(5, firstCart.get(15).getQuantity());
        assertEquals(3, secondCart.get(15).getQuantity());

        verify(repository).findByUserIdAndProductId(1, 15);
        verify(repository).save(same(firstItem));
        verify(repository, never()).save(same(secondItem));
    }

    // Issue #8: Clear a populated shopping cart
    @Test
    void clearCart_shouldReturnEmptyCart()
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

        List<CartItem> cartItems = new ArrayList<>();
        cartItems.add(cartItem);

        when(repository.findByUserId(1)).thenReturn(cartItems);

        // Simulate deleting the user's cart items from the database
        doAnswer(invocation -> {
            cartItems.clear();
            return null;
        }).when(repository).deleteByUserId(1);

        // Act
        ShoppingCart result = service.clearCart(1);

        // Assert
        assertNotNull(result);
        assertTrue(result.getItems().isEmpty());
        assertTrue(cartItems.isEmpty());
        assertEquals(BigDecimal.ZERO, result.getTotal());

        verify(repository).deleteByUserId(1);
        verify(repository).findByUserId(1);
        verifyNoInteractions(productService);
    }

    // Issue #8: Verify repeated deletion is safe
    @Test
    void clearCart_shouldHandleAlreadyEmptyCart()
    {
        // Arrange
        ShoppingCartRepository repository = mock(ShoppingCartRepository.class);
        ProductService productService = mock(ProductService.class);

        ShoppingCartService service =
                new ShoppingCartService(repository, productService);

        when(repository.findByUserId(1)).thenReturn(List.of());

        // Act
        ShoppingCart firstResult = service.clearCart(1);
        ShoppingCart secondResult = service.clearCart(1);

        // Assert
        assertTrue(firstResult.getItems().isEmpty());
        assertTrue(secondResult.getItems().isEmpty());

        assertEquals(BigDecimal.ZERO, firstResult.getTotal());
        assertEquals(BigDecimal.ZERO, secondResult.getTotal());

        verify(repository, times(2)).deleteByUserId(1);
        verify(repository, times(2)).findByUserId(1);
        verifyNoInteractions(productService);
    }

    // Issue #8: Verify clearing one cart does not affect another user
    @Test
    void clearCart_shouldKeepOtherUsersCartsUnchanged()
    {
        // Arrange
        ShoppingCartRepository repository = mock(ShoppingCartRepository.class);
        ProductService productService = mock(ProductService.class);

        ShoppingCartService service =
                new ShoppingCartService(repository, productService);

        CartItem firstItem = new CartItem();
        firstItem.setUserId(1);
        firstItem.setProductId(15);
        firstItem.setQuantity(2);

        CartItem secondItem = new CartItem();
        secondItem.setUserId(2);
        secondItem.setProductId(15);
        secondItem.setQuantity(1);

        List<CartItem> firstUserItems = new ArrayList<>();
        firstUserItems.add(firstItem);

        Product product = mock(Product.class);

        when(product.getProductId()).thenReturn(15);
        when(product.getPrice()).thenReturn(new BigDecimal("39.99"));

        when(repository.findByUserId(1))
                .thenReturn(firstUserItems);

        when(repository.findByUserId(2))
                .thenReturn(List.of(secondItem));

        when(productService.getById(15)).thenReturn(product);

        // Simulate deleting only the first user's cart
        doAnswer(invocation -> {
            firstUserItems.clear();
            return null;
        }).when(repository).deleteByUserId(1);

        // Act
        ShoppingCart firstCart = service.clearCart(1);
        ShoppingCart secondCart = service.getByUserId(2);

        // Assert
        assertTrue(firstCart.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, firstCart.getTotal());

        assertEquals(1, secondCart.getItems().size());
        assertTrue(secondCart.contains(15));
        assertEquals(1, secondCart.get(15).getQuantity());
        assertEquals(new BigDecimal("39.99"), secondCart.getTotal());

        verify(repository).deleteByUserId(1);
        verify(repository, never()).deleteByUserId(2);
    }

    // Remove one product and keep the rest of the cart
    @Test
    void removeProduct_shouldDeleteOnlyThatItem()
    {
        // Arrange
        ShoppingCartRepository repository = mock(ShoppingCartRepository.class);
        ProductService productService = mock(ProductService.class);

        ShoppingCartService service = new ShoppingCartService(repository, productService);

        CartItem removed = new CartItem();
        removed.setUserId(1);
        removed.setProductId(15);
        removed.setQuantity(2);

        CartItem kept = new CartItem();
        kept.setUserId(1);
        kept.setProductId(20);
        kept.setQuantity(1);

        Product keptProduct = new Product();
        keptProduct.setProductId(20);
        keptProduct.setPrice(new BigDecimal("39.99"));

        when(repository.findByUserIdAndProductId(1, 15)).thenReturn(removed);
        when(repository.findByUserId(1)).thenReturn(List.of(kept));
        when(productService.getById(20)).thenReturn(keptProduct);

        // Act
        ShoppingCart result = service.removeProduct(1, 15);

        // Assert
        assertEquals(1, result.getItems().size());
        assertTrue(result.contains(20));

        verify(repository).delete(removed);
        verify(repository, never()).deleteByUserId(anyInt());
    }

    // Reject a product that is not in this user's cart
    @Test
    void removeProduct_shouldThrowWhenItemIsNotInCart()
    {
        // Arrange
        ShoppingCartRepository repository = mock(ShoppingCartRepository.class);
        ProductService productService = mock(ProductService.class);

        ShoppingCartService service = new ShoppingCartService(repository, productService);

        when(repository.findByUserIdAndProductId(1, 15)).thenReturn(null);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.removeProduct(1, 15)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(repository, never()).delete(any());
    }
}
