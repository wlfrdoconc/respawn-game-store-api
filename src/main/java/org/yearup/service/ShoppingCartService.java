package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.ShoppingCart;
import org.yearup.repository.ShoppingCartRepository;
import org.yearup.models.CartItem;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.Product;
// Provides HTTP status codes such as 404, 400, and 200
import org.springframework.http.HttpStatus;
// Throws exceptions with a specific HTTP status code and error message
import org.springframework.web.server.ResponseStatusException;
// Ensures database operations execute as a single transaction
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    // Issue #5: Retrieve shopping cart
    public ShoppingCart getByUserId(int userId)
    {
       // Create an empty shopping cart
        ShoppingCart shoppingCart = new ShoppingCart();

        // Retrieve all cart records belonging to the user
        List<CartItem> cartItems = shoppingCartRepository.findByUserId(userId);

        // Convert each database record into a shopping cart item
        for (CartItem cartItem: cartItems) {
            ShoppingCartItem item = new ShoppingCartItem();

            // Retrieve product details
            Product product = productService.getById(cartItem.getProductId());

            // Set product, quantity and discount
            item.setProduct(product);
            item.setQuantity(cartItem.getQuantity());

            // Add item to the shopping cart
            shoppingCart.add(item);
        }

        return shoppingCart;

    }

    // Issue #6: Add product to shopping cart
    @Transactional
    public ShoppingCart addProduct(int userId, int productId) {

        // Validate product exists
        Product product = productService.getById(productId);

        // If product doesn't exist, throw ResponseStatusException
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }

        // Check if the product already exists in the user's cart
        CartItem cartItem = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (cartItem == null) {
            // Create a new cart item with quantity 1
            cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(productId);
            cartItem.setQuantity(1);
        }
        else {
            // If the item already exists in the cart, increment the existing quantity by 1
            cartItem.setQuantity(cartItem.getQuantity() + 1);
        }

        // Save changes to the database
        shoppingCartRepository.save(cartItem);

        // Return the updated shopping cart
        return getByUserId(userId);
    }

    // Issue #7: Update shopping cart quantity
    @Transactional
    public ShoppingCart updateQuantity(int userId, int productId, int quantity) {
        // Validate that the quantity is positive
        if (quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");
        }

        // Find the product in the current user's cart
        CartItem cartItem = shoppingCartRepository
                .findByUserIdAndProductId(userId, productId);

        // Verify that the item exists in the cart
        if (cartItem == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product not found in cart");
        }

        // Replace the existing quantity
        cartItem.setQuantity(quantity);

        // Save changes to the database
        shoppingCartRepository.save(cartItem);

        // Return the updated shopping cart
        return getByUserId(userId);
    }

    // Remove one product from the current user's shopping cart
    @Transactional
    public ShoppingCart removeProduct(int userId, int productId) {

        // Find the product in the current user's cart
        CartItem cartItem = shoppingCartRepository
                .findByUserIdAndProductId(userId, productId);

        // Verify that the item exists in the cart
        if (cartItem == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product not found in cart");
        }

        // Delete only this item
        shoppingCartRepository.delete(cartItem);

        // Return the updated shopping cart
        return getByUserId(userId);
    }

    // Issue #8: Clear the current user's shopping cart
    @Transactional
    public ShoppingCart clearCart(int userId)
    {
        // Delete all cart items belonging to the current user
        shoppingCartRepository.deleteByUserId(userId);

        // Return the empty shopping cart
        return getByUserId(userId);
    }
}
