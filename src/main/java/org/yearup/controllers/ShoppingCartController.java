package org.yearup.controllers;

import org.yearup.models.ShoppingCart;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.security.Principal;

// convert this class to a REST controller
// only logged in users should have access to these actions
@RestController
@RequestMapping("/cart")
@CrossOrigin
@PreAuthorize("isAuthenticated()")

public class ShoppingCartController
{
    // Shopping cart controller that depends on the service layer
    private ShoppingCartService shoppingCartService;
    private UserService userService;

    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService) {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }


    // each method in this controller requires a Principal object as a parameter
    @GetMapping
    public ShoppingCart getCart(Principal principal)
    {
        // Get the currently logged-in user
        String userName = principal.getName();

        // Finds database user by username
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // Retrieves the current user's shopping cart
        return shoppingCartService.getByUserId(userId);
    }

    // TODO #6: Add a product to the cart
    // POST /cart/products/{productId}
    // Return updated cart with 201 Created


    // TODO #7: Update product quantity
    // PUT /cart/products/{productId}
    // Return updated cart with 200 OK


    // TODO #8: Clear the current user's shopping cart
    // DELETE /cart
    // Return empty cart with 200 OK

}
