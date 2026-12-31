package org.yearup.controllers;

import org.junit.jupiter.api.Test;
import org.yearup.models.ShoppingCart;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

import java.security.Principal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShoppingCartControllerTest
{
    @Test
    void getCart_shouldReturnCurrentUsersCart()
    {
        // Arrange
        ShoppingCartService shoppingCartService =
                mock(ShoppingCartService.class);

        UserService userService = mock(UserService.class);
        Principal principal = mock(Principal.class);
        User user = mock(User.class);

        ShoppingCartController controller =
                new ShoppingCartController(shoppingCartService, userService);

        ShoppingCart expectedCart = new ShoppingCart();

        when(principal.getName()).thenReturn("user");
        when(userService.getByUserName("user")).thenReturn(user);
        when(user.getId()).thenReturn(1);
        when(shoppingCartService.getByUserId(1)).thenReturn(expectedCart);

        // Act
        ShoppingCart result = controller.getCart(principal);

        // Assert
        assertSame(expectedCart, result);

        verify(userService).getByUserName("user");
        verify(shoppingCartService).getByUserId(1);
    }

    // Issue #6: Add a product to the current user's cart
    @Test
    void addProduct_shouldReturnUpdatedCart()
    {
        // Arrange
        ShoppingCartService shoppingCartService =
                mock(ShoppingCartService.class);

        UserService userService = mock(UserService.class);
        Principal principal = mock(Principal.class);
        User user = mock(User.class);

        ShoppingCartController controller =
                new ShoppingCartController(shoppingCartService, userService);

        ShoppingCart expectedCart = new ShoppingCart();

        when(principal.getName()).thenReturn("user");
        when(userService.getByUserName("user")).thenReturn(user);
        when(user.getId()).thenReturn(1);

        when(shoppingCartService.addProduct(1, 15))
                .thenReturn(expectedCart);

        // Act
        ShoppingCart result = controller.addProduct(15, principal);

        // Assert
        assertSame(expectedCart, result);

        verify(userService).getByUserName("user");
        verify(shoppingCartService).addProduct(1, 15);
    }

    // Issue #6: Handle a nonexistent product
    @Test
    void addProduct_shouldThrowExceptionWhenProductNotFound()
    {
        // Arrange
        ShoppingCartService shoppingCartService = mock(ShoppingCartService.class);

        UserService userService = mock(UserService.class);
        Principal principal = mock(Principal.class);
        User user = mock(User.class);

        ShoppingCartController controller = new ShoppingCartController(shoppingCartService, userService);

        when(principal.getName()).thenReturn("user");
        when(userService.getByUserName("user")).thenReturn(user);
        when(user.getId()).thenReturn(1);

        when(shoppingCartService.addProduct(1, 999))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.addProduct(999, principal)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(shoppingCartService).addProduct(1, 999);
    }

    // Issue #7: Successfully update product quantity
    @Test
    void updateQuantity_shouldReturnUpdatedCart()
    {
        // Arrange
        ShoppingCartService shoppingCartService =
                mock(ShoppingCartService.class);

        UserService userService = mock(UserService.class);
        Principal principal = mock(Principal.class);
        User user = mock(User.class);

        ShoppingCartController controller =
                new ShoppingCartController(shoppingCartService, userService);

        ShoppingCart expectedCart = new ShoppingCart();

        when(principal.getName()).thenReturn("user");
        when(userService.getByUserName("user")).thenReturn(user);
        when(user.getId()).thenReturn(1);

        when(shoppingCartService.updateQuantity(1, 15, 5))
                .thenReturn(expectedCart);

        Map<String, Object> body = Map.of("quantity", 5);

        // Act
        ShoppingCart result =
                controller.updateQuantity(15, body, principal);

        // Assert
        assertSame(expectedCart, result);

        verify(userService).getByUserName("user");
        verify(shoppingCartService).updateQuantity(1, 15, 5);
    }

    // Issue #7: Reject a missing quantity
    @Test
    void updateQuantity_shouldRejectMissingQuantity()
    {
        // Arrange
        ShoppingCartService shoppingCartService =
                mock(ShoppingCartService.class);

        UserService userService = mock(UserService.class);
        Principal principal = mock(Principal.class);

        ShoppingCartController controller =
                new ShoppingCartController(shoppingCartService, userService);

        Map<String, Object> body = Map.of();

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.updateQuantity(15, body, principal)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verifyNoInteractions(shoppingCartService);
    }

    // Issue #7: Reject decimal quantity
    @Test
    void updateQuantity_shouldRejectDecimalQuantity()
    {
        // Arrange
        ShoppingCartService shoppingCartService =
                mock(ShoppingCartService.class);

        UserService userService = mock(UserService.class);
        Principal principal = mock(Principal.class);

        ShoppingCartController controller =
                new ShoppingCartController(shoppingCartService, userService);

        Map<String, Object> body = Map.of("quantity", 2.5);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.updateQuantity(15, body, principal)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verifyNoInteractions(shoppingCartService);
    }

    // Issue #7: Reject a missing request body
    @Test
    void updateQuantity_shouldRejectMissingRequestBody()
    {
        // Arrange
        ShoppingCartService shoppingCartService =
                mock(ShoppingCartService.class);

        UserService userService = mock(UserService.class);
        Principal principal = mock(Principal.class);

        ShoppingCartController controller =
                new ShoppingCartController(shoppingCartService, userService);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.updateQuantity(15, null, principal)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verifyNoInteractions(shoppingCartService);
    }

    // Issue #8: Clear the current authenticated user's shopping cart
    @Test
    void clearCart_shouldClearCurrentUsersCart()
    {
        // Arrange
        ShoppingCartService shoppingCartService =
                mock(ShoppingCartService.class);

        UserService userService = mock(UserService.class);
        Principal principal = mock(Principal.class);
        User user = mock(User.class);

        ShoppingCartController controller =
                new ShoppingCartController(shoppingCartService, userService);

        ShoppingCart expectedCart = new ShoppingCart();

        when(principal.getName()).thenReturn("testuser");
        when(userService.getByUserName("testuser")).thenReturn(user);
        when(user.getId()).thenReturn(1);

        when(shoppingCartService.clearCart(1))
                .thenReturn(expectedCart);

        // Act
        ShoppingCart result = controller.clearCart(principal);

        // Assert
        assertSame(expectedCart, result);
        assertTrue(result.getItems().isEmpty());

        verify(userService).getByUserName("testuser");
        verify(shoppingCartService).clearCart(1);
    }

    // Remove one product from the current user's cart
    @Test
    void removeProduct_shouldReturnUpdatedCart()
    {
        // Arrange
        ShoppingCartService shoppingCartService =
                mock(ShoppingCartService.class);

        UserService userService = mock(UserService.class);
        Principal principal = mock(Principal.class);
        User user = mock(User.class);

        ShoppingCartController controller =
                new ShoppingCartController(shoppingCartService, userService);

        ShoppingCart expectedCart = new ShoppingCart();

        when(principal.getName()).thenReturn("user");
        when(userService.getByUserName("user")).thenReturn(user);
        when(user.getId()).thenReturn(1);

        when(shoppingCartService.removeProduct(1, 15))
                .thenReturn(expectedCart);

        // Act
        ShoppingCart result = controller.removeProduct(15, principal);

        // Assert
        assertSame(expectedCart, result);

        verify(shoppingCartService).removeProduct(1, 15);
        verify(shoppingCartService, never()).clearCart(anyInt());
    }
}
