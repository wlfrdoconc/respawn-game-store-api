package org.yearup.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.yearup.models.*;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.OrderLineItemRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    private UserService userService;
    private ShoppingCartService shoppingCartService;
    private ProfileService profileService;
    private ProductService productService;
    private OrderRepository orderRepository;
    private OrderLineItemRepository orderLineItemRepository;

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
        productService = mock(ProductService.class);
        orderRepository = mock(OrderRepository.class);
        orderLineItemRepository = mock(OrderLineItemRepository.class);

        orderService = new OrderService(
                userService,
                shoppingCartService,
                profileService,
                productService,
                new SalesTaxService(),
                orderRepository,
                orderLineItemRepository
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

        // Create sample shopping cart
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

        // Enough stock unless a test says otherwise
        when(productService.reduceStock(anyInt(), anyInt()))
                .thenReturn(true);
    }

    // Issue #17: Successfully construct an order
    @Test
    void buildOrder_shouldConstructValidOrder() {

        Order actual = orderService.buildOrder("user");

        assertNotNull(actual);
        assertEquals(1, actual.getUserId());
        assertNotNull(actual.getDate());
        assertEquals("123 Main Street", actual.getAddress());
        assertEquals("Milpitas", actual.getCity());
        assertEquals("CA", actual.getState());
        assertEquals("95035", actual.getZip());
        assertEquals(BigDecimal.ZERO, actual.getShippingAmount());

        assertEquals(1, actual.getLineItems().size());

        OrderLineItem item = actual.getLineItems().get(0);

        assertEquals(1, item.getProduct().getProductId());
        assertEquals(2, item.getQuantity());
        assertEquals(new BigDecimal("59.99"), item.getSalesPrice());
        assertEquals(BigDecimal.ZERO, item.getDiscount());

        verify(userService).getByUserName("user");
        verify(shoppingCartService).getByUserId(1);
        verify(profileService).getByUserId(1);

        verify(shoppingCartService, never()).clearCart(anyInt());
    }

    // Sales tax: 7.25% of 119.98 in California
    @Test
    void buildOrder_shouldAddSalesTaxForTheShippingState() {

        Order actual = orderService.buildOrder("user");

        assertEquals(new BigDecimal("119.98"), actual.getSubtotal());
        assertEquals(new BigDecimal("8.70"), actual.getTaxAmount());
        assertEquals(new BigDecimal("128.68"), actual.getTotal());
    }

    // Sales tax: the preview points out a ZIP code from another state
    @Test
    void previewOrder_shouldRejectZipCodeFromAnotherState() {

        profile.setZip("75051");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.previewOrder("user")
        );

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT,
                exception.getStatusCode());
    }

    // Sales tax: the order itself goes through, taxed by its ZIP code
    @Test
    void buildOrder_shouldTaxByZipCodeWhenTheStateDoesNotMatch() {

        profile.setState("TX");
        profile.setZip("12345");

        Order actual = orderService.buildOrder("user");

        // New York: 4% of 119.98
        assertEquals(new BigDecimal("4.80"), actual.getTaxAmount());
    }

    // Sales tax: nothing is saved if the ZIP code isn't a real one
    @Test
    void checkout_shouldRejectInvalidZipCode() {

        profile.setZip("9503");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.checkout("user")
        );

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT,
                exception.getStatusCode());

        verifyNoInteractions(
                productService, orderRepository, orderLineItemRepository);
        verify(shoppingCartService, never()).clearCart(anyInt());
    }

    // Issue #17: Reject empty shopping cart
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

    // Issue #17: Reject incomplete shipping information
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

    // Issue #17: Reject unknown user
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

        assertEquals("User not found", exception.getReason());

        verifyNoInteractions(shoppingCartService, profileService);
    }

    // Issue #17: Reject unauthenticated user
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

    // Issue #21: Save order and clear the authenticated user's cart
    @Test
    void checkout_shouldSaveOrderAndClearCart() {

        when(orderRepository.saveAndFlush(any(Order.class)))
                .thenAnswer(invocation -> {

                    Order order = invocation.getArgument(0);
                    order.setOrderId(100);

                    return order;
                });

        when(orderLineItemRepository.saveAllAndFlush(anyList()))
                .thenAnswer(invocation -> {

                    List<OrderLineItem> items =
                            invocation.getArgument(0);

                    items.get(0).setOrderLineItemId(1);

                    return items;
                });

        Order actual = orderService.checkout("user");

        assertEquals(100, actual.getOrderId());
        assertEquals(1, actual.getUserId());
        assertEquals(1, actual.getLineItems().size());

        OrderLineItem item = actual.getLineItems().get(0);

        assertEquals(100, item.getOrderId());
        assertEquals(2, item.getQuantity());
        assertEquals(new BigDecimal("59.99"), item.getSalesPrice());

        // Verify the operations occurred in the correct order
        InOrder executionOrder = inOrder(
                productService,
                orderRepository,
                orderLineItemRepository,
                shoppingCartService
        );

        executionOrder.verify(productService)
                .reduceStock(1, 2);

        executionOrder.verify(orderRepository)
                .saveAndFlush(any(Order.class));

        executionOrder.verify(orderLineItemRepository)
                .saveAllAndFlush(anyList());

        executionOrder.verify(shoppingCartService)
                .clearCart(1);

        // Verify the cart is cleared only for the current user
        verify(shoppingCartService, times(1)).clearCart(anyInt());
    }

    // Issue #21: Do not clear cart if line item persistence fails
    @Test
    void checkout_shouldNotClearCartWhenSavingItemsFails() {

        when(orderRepository.saveAndFlush(any(Order.class)))
                .thenAnswer(invocation -> {

                    Order order = invocation.getArgument(0);
                    order.setOrderId(100);

                    return order;
                });

        when(orderLineItemRepository.saveAllAndFlush(anyList()))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(
                RuntimeException.class,
                () -> orderService.checkout("user")
        );

        verify(shoppingCartService, never()).clearCart(anyInt());
    }

    // Reject the order when there isn't enough stock
    @Test
    void checkout_shouldRejectOrderWhenStockIsShort() {

        when(productService.reduceStock(1, 2)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.checkout("user")
        );

        assertEquals(HttpStatus.CONFLICT,
                exception.getStatusCode());

        assertEquals("Not enough stock for Elden Ring",
                exception.getReason());

        verifyNoInteractions(
                orderRepository,
                orderLineItemRepository
        );

        verify(shoppingCartService, never()).clearCart(anyInt());
    }

    // Issue #21: Reject invalid checkout before database writes
    @Test
    void checkout_shouldNotPersistEmptyCart() {

        when(shoppingCartService.getByUserId(1))
                .thenReturn(new ShoppingCart());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.checkout("user")
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verifyNoInteractions(
                orderRepository,
                orderLineItemRepository
        );

        verify(shoppingCartService, never()).clearCart(anyInt());
    }

    // Order history: each order gets its own line items
    @Test
    void getOrders_shouldGiveEachOrderItsOwnLineItems() {

        Order newer = pastOrder(8);
        Order older = pastOrder(5);

        OrderLineItem first = pastLineItem(5);
        OrderLineItem second = pastLineItem(8);
        OrderLineItem third = pastLineItem(8);

        when(orderRepository.findByUserIdOrderByDateDescOrderIdDesc(1))
                .thenReturn(List.of(newer, older));

        when(orderLineItemRepository
                .findByOrderIdInOrderByOrderLineItemId(List.of(8, 5)))
                .thenReturn(List.of(first, second, third));

        List<Order> actual = orderService.getOrders("user");

        assertEquals(List.of(newer, older), actual);
        assertEquals(List.of(second, third), newer.getLineItems());
        assertEquals(List.of(first), older.getLineItems());
    }

    // Order history: a new customer has no orders yet
    @Test
    void getOrders_shouldReturnEmptyListWhenThereAreNoOrders() {

        when(orderRepository.findByUserIdOrderByDateDescOrderIdDesc(1))
                .thenReturn(List.of());

        assertTrue(orderService.getOrders("user").isEmpty());

        verifyNoInteractions(orderLineItemRepository);
    }

    // Order history: a token for a deleted account is refused
    @Test
    void getOrders_shouldRejectUnknownUser() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.getOrders("missing")
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());

        verifyNoInteractions(orderRepository);
    }

    private Order pastOrder(int orderId) {

        Order order = new Order();
        order.setOrderId(orderId);
        order.setUserId(1);

        return order;
    }

    private OrderLineItem pastLineItem(int orderId) {

        OrderLineItem item = new OrderLineItem();
        item.setOrderId(orderId);

        return item;
    }
}
