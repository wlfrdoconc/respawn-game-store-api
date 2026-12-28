package org.yearup.controllers;

import org.junit.jupiter.api.Test;
import org.yearup.models.ShoppingCart;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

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
}