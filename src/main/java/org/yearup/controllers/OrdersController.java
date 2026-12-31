package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Order;
import org.yearup.service.OrderService;

import java.security.Principal;
import java.util.List;

// Issue #21: Expose authenticated checkout endpoint
@RestController
@RequestMapping("/orders")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class OrdersController {

    private final OrderService orderService;

    public OrdersController(OrderService orderService) {
        this.orderService = orderService;
    }

    // GET /orders
    // Retrieve the current user's past orders, newest first
    @GetMapping
    public List<Order> getOrders(Principal principal) {

        // The user always comes from the token, never from the request
        return orderService.getOrders(principal.getName());
    }

    // GET /orders/preview
    // Show what checkout would charge, without ordering anything
    @GetMapping("/preview")
    public Order previewOrder(Principal principal) {

        return orderService.previewOrder(principal.getName());
    }

    // Issue #21: POST /orders
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order checkout(Principal principal) {

        // Retrieve the authenticated user's username
        String username = principal == null
                ? null : principal.getName();

        // Process and return the completed order
        return orderService.checkout(username);
    }
}
