package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final UserService userService;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;

    public OrderService(UserService userService,
                        ShoppingCartService shoppingCartService,
                        ProfileService profileService) {

        this.userService = userService;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
    }

    // Issue #17: Validate checkout and construct an order
    public Order buildOrder(String username) {

        // Retrieve the authenticated user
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

        return order;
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