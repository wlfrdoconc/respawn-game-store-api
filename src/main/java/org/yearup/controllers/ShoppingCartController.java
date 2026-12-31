package org.yearup.controllers;

import org.yearup.models.ShoppingCart;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
// Reads JSON request data as key-value pairs
import java.util.Map;
// Throws exceptions with specific HTTP status codes and error messages.
import org.springframework.web.server.ResponseStatusException;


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


    // Issue #5: Retrieve shopping cart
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

    // Issue #6: Add a product to the cart
    // POST /cart/products/{productId}
    @PostMapping("/products/{productId}")
    @ResponseStatus(HttpStatus.CREATED)

    // Add a product to the current user's shopping cart
    public ShoppingCart addProduct(@PathVariable int productId, Principal principal) {

        // Get the currently logged-in user
        String userName = principal.getName();

        // Retrieve the user's ID
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // Add the product and return the updated cart
        return shoppingCartService.addProduct(userId, productId);

    }

    // Issue #7: Update shopping cart product quantity
    @PutMapping("/products/{productId}")
    public ShoppingCart updateQuantity(
            @PathVariable int productId,
            @RequestBody(required = false) Map<String, Object> body,
            Principal principal)
    {
        // Validate that the request contains an integer quantity
        if (body == null || !(body.get("quantity") instanceof Integer)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A valid integer quantity is required");
        }

        // Retrieve the requested quantity
        int quantity = (Integer) body.get("quantity");

        // Get the currently logged-in user
        String userName = principal.getName();

        // Retrieve the user's ID
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // Update quantity and return the shopping cart
        return shoppingCartService.updateQuantity(userId, productId, quantity);
    }

    // Remove one product from the cart
    // DELETE /cart/products/{productId}
    @DeleteMapping("/products/{productId}")
    public ShoppingCart removeProduct(@PathVariable int productId, Principal principal)
    {
        // Get the currently logged-in user
        String userName = principal.getName();

        // Retrieve the user's ID
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // Remove the product and return the updated cart
        return shoppingCartService.removeProduct(userId, productId);
    }

    // Issue #8: Clear the current user's shopping cart
    @DeleteMapping
    public ShoppingCart clearCart(Principal principal)
    {
        // Get the currently logged-in user
        String userName = principal.getName();

        // Retrieve the user's ID
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // Clear and return the user's shopping cart
        return shoppingCartService.clearCart(userId);
    }

}
