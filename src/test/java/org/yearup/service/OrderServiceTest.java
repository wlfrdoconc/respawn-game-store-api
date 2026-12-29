package org.yearup.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Issue #17: Test checkout validation and order construction
class OrderServiceTest {

    private UserService userService;
    private ShoppingCartService shoppingCartService;
    private ProfileService profileService;
    private OrderService orderService;

    private User user;
    private Profile profile;
    private ShoppingCart cart;
    private Product product;

    @BeforeEach
    void setUp() {

        userService = mock(UserService.class);
        shoppingCartService = mock(ShoppingCartService.class);
        profileService = mock(ProfileService.class);

        orderService = new OrderService(
                userService,
                shoppingCartService,
                profileService
        );

        // Create sample user
        user = new User(
                1, "user", "password", "ROLE_USER"
        );

        // Create sample shipping profile
        profile = new Profile();
        profile.setUserId(1);
        profile.setAddress("123 Main Street");
        profile.setCity("Milpitas");
        profile.setState("CA");
        profile.setZip("95035");

        // Create sample product
        product = new Product();
        product.setProductId(1);
        product.setName("Elden Ring");
        product.setPrice(new BigDecimal("59.99"));

        // Create shopping cart with two copies of Elden Ring
        ShoppingCartItem item = new ShoppingCartItem();
        item.setProduct(product);
        item.setQuantity(2);
        item.setDiscountPercent(BigDecimal.ZERO);

        cart = new ShoppingCart();
        cart.add(item);

        when(userService.getByUserName("user"))
                .thenReturn(user);

        when(shoppingCartService.getByUserId(1))
                .thenReturn(cart);

        when(profileService.getByUserId(1))
                .thenReturn(profile);
    }

    // Test 1: Successfully construct an order
    @Test
    void buildOrder_shouldConstructValidOrder() {

        // Act
        Order actual = orderService.buildOrder("user");

        // Assert order information
        assertNotNull(actual);
        assertEquals(1, actual.getUserId());
        assertNotNull(actual.getDate());
        assertEquals("123 Main Street", actual.getAddress());
        assertEquals("Milpitas", actual.getCity());
        assertEquals("CA", actual.getState());
        assertEquals("95035", actual.getZip());
        assertEquals(BigDecimal.ZERO, actual.getShippingAmount());

        // Assert order line item information
        assertEquals(1, actual.getLineItems().size());

        OrderLineItem lineItem = actual.getLineItems().get(0);

        assertEquals(1, lineItem.getProduct().getProductId());
        assertEquals(2, lineItem.getQuantity());
        assertEquals(new BigDecimal("59.99"),
                lineItem.getSalesPrice());
        assertEquals(BigDecimal.ZERO, lineItem.getDiscount());

        // Verify current user's information was retrieved
        verify(userService).getByUserName("user");
        verify(shoppingCartService).getByUserId(1);
        verify(profileService).getByUserId(1);

        // Cart should not be cleared during order construction
        verify(shoppingCartService, never()).clearCart(anyInt());
    }

    // Test 2: Reject an empty shopping cart
    @Test
    void buildOrder_shouldRejectEmptyCart() {

        when(shoppingCartService.getByUserId(1))
                .thenReturn(new ShoppingCart());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.buildOrder("user")
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Shopping cart is empty",
                exception.getReason());

        verifyNoInteractions(profileService);
    }

    // Test 3: Reject incomplete shipping information
    @Test
    void buildOrder_shouldRejectIncompleteShippingDetails() {

        profile.setAddress("");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.buildOrder("user")
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Complete shipping information is required",
                exception.getReason());
    }

    // Test 4: Reject an unknown user
    @Test
    void buildOrder_shouldRejectUnknownUser() {

        when(userService.getByUserName("unknown"))
                .thenReturn(null);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.buildOrder("unknown")
        );

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatusCode());

        assertEquals("User not found",
                exception.getReason());

        verifyNoInteractions(shoppingCartService, profileService);
    }

    // Test 5: Reject an unauthenticated user
    @Test
    void buildOrder_shouldRejectUnauthenticatedUser() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.buildOrder(null)
        );

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatusCode());

        verifyNoInteractions(
                userService,
                shoppingCartService,
                profileService
        );
    }
}