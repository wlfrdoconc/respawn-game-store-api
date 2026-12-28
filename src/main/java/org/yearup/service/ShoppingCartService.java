package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.ShoppingCart;
import org.yearup.repository.ShoppingCartRepository;
import org.yearup.models.CartItem;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.Product;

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

    // add additional methods here
}
