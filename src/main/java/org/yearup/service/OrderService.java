package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import org.yearup.models.*;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.OrderLineItemRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final UserService userService;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;
    private final ProductService productService;
    private final SalesTaxService salesTaxService;
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;

    public OrderService(UserService userService,
                        ShoppingCartService shoppingCartService,
                        ProfileService profileService,
                        ProductService productService,
                        SalesTaxService salesTaxService,
                        OrderRepository orderRepository,
                        OrderLineItemRepository orderLineItemRepository) {

        this.userService = userService;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
        this.productService = productService;
        this.salesTaxService = salesTaxService;
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
    }

    // Retrieve a user's past orders with their line items, newest first
    @Transactional(readOnly = true)
    public List<Order> getOrders(String username) {

        User user = userService.getByUserName(username);

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "User not found");
        }

        List<Order> orders = orderRepository
                .findByUserIdOrderByDateDescOrderIdDesc(user.getId());

        if (orders.isEmpty()) {
            return orders;
        }

        // Load every line item in one query, then give each order its own
        List<Integer> orderIds = orders.stream()
                .map(Order::getOrderId)
                .toList();

        Map<Integer, List<OrderLineItem>> itemsByOrder =
                orderLineItemRepository
                        .findByOrderIdInOrderByOrderLineItemId(orderIds)
                        .stream()
                        .collect(Collectors.groupingBy(
                                OrderLineItem::getOrderId));

        for (Order order : orders) {
            order.setLineItems(itemsByOrder.getOrDefault(
                    order.getOrderId(), List.of()));
        }

        return orders;
    }

    // Issue #17: Validate checkout and construct an order
    public Order buildOrder(String username) {

        // Validate authentication
        if (username == null || username.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        User user = userService.getByUserName(username);

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "User not found");
        }

        int userId = user.getId();

        // Retrieve the current user's shopping cart
        ShoppingCart cart = shoppingCartService.getByUserId(userId);

        // Prevent checkout with an empty cart
        if (cart.getItems().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Shopping cart is empty");
        }

        // Retrieve and validate shipping information
        Profile profile = profileService.getByUserId(userId);
        validateShippingDetails(profile);

        // Construct the order
        Order order = new Order();

        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());
        order.setShippingAmount(BigDecimal.ZERO);

        List<OrderLineItem> lineItems = new ArrayList<>();

        // Convert each cart item into an order line item
        for (ShoppingCartItem cartItem : cart.getItems().values()) {

            OrderLineItem lineItem = new OrderLineItem();

            lineItem.setProduct(cartItem.getProduct());
            lineItem.setQuantity(cartItem.getQuantity());
            lineItem.setSalesPrice(cartItem.getProduct().getPrice());
            lineItem.setDiscount(cartItem.getDiscountPercent());

            lineItems.add(lineItem);
        }

        order.setLineItems(lineItems);

        order.setTaxAmount(salesTaxService.estimate(
                order.getSubtotal(), order.getZip()));

        return order;
    }

    // Show what checkout would charge, and point out a mismatched address
    public Order previewOrder(String username) {

        Order order = buildOrder(username);

        salesTaxService.requireMatch(order.getZip(), order.getState());

        return order;
    }

    // ===== INTERESTING PIECE OF CODE: TRANSACTIONAL CHECKOUT =====
    // Issue #21: Persist checkout and clear cart atomically

    // Checkout updates inventory, saves the order and line items, and clears the cart.
    // @Transactional rolls back all changes if checkout fails, keeping the database consistent.

    @Transactional
    public Order checkout(String username) {

        // Validate and construct the order
        Order order = buildOrder(username);

        List<OrderLineItem> lineItems = order.getLineItems();

        // Reduce inventory or reject the order
        reduceStock(lineItems);

        // Save the order and obtain its generated ID
        Order savedOrder = orderRepository.saveAndFlush(order);

        // Associate each line item with the saved order
        for (OrderLineItem lineItem : lineItems) {
            lineItem.setOrderId(savedOrder.getOrderId());
        }

        // Save all order line items
        List<OrderLineItem> savedLineItems =
                orderLineItemRepository.saveAllAndFlush(lineItems);

        savedOrder.setLineItems(savedLineItems);

        // Clear only the authenticated user's cart
        shoppingCartService.clearCart(savedOrder.getUserId());

        return savedOrder;
    }

// ===== END OF INTERESTING PIECE OF CODE =====

    // If any product is short, the exception rolls back the whole checkout
    private void reduceStock(List<OrderLineItem> lineItems) {

        // Always in the same order, so two checkouts can't block each other
        List<OrderLineItem> sorted = lineItems.stream()
                .sorted(Comparator.comparingInt(
                        item -> item.getProduct().getProductId()))
                .toList();

        for (OrderLineItem item : sorted) {

            Product product = item.getProduct();

            if (!productService.reduceStock(
                    product.getProductId(), item.getQuantity())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Not enough stock for " + product.getName());
            }
        }
    }

    // Issue #17: Validate required shipping details
    private void validateShippingDetails(Profile profile) {

        if (profile == null
                || isInvalid(profile.getAddress(), 100)
                || isInvalid(profile.getCity(), 50)
                || isInvalid(profile.getState(), 50)
                || isInvalid(profile.getZip(), 20)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Complete shipping information is required");
        }
    }

    // Check for missing, blank or excessively long values
    private boolean isInvalid(String value, int maxLength) {

        return value == null
                || value.isBlank()
                || value.length() > maxLength;
    }
}