package org.yearup.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.repository.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

// Verify that checkout takes products out of stock, using an in-memory H2 database
@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:checkout-stock-test",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never"
})
@Import({
        OrderService.class,
        UserService.class,
        ShoppingCartService.class,
        ProfileService.class,
        ProductService.class,
        SalesTaxService.class
})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class OrderStockIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ShoppingCartService shoppingCartService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ShoppingCartRepository shoppingCartRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderLineItemRepository orderLineItemRepository;

    private int categoryId;

    @BeforeEach
    void setUp() {
        orderLineItemRepository.deleteAll();
        orderRepository.deleteAll();
        shoppingCartRepository.deleteAll();
        productRepository.deleteAll();
        profileRepository.deleteAll();
        userRepository.deleteAll();

        categoryId = categoryRepository.save(
                new Category(0, "Games", "Test category")
        ).getCategoryId();
    }

    private int createShopper(String username) {

        int userId = userRepository.save(
                new User(0, username, "test-password", "ROLE_USER")
        ).getId();

        profileRepository.save(new Profile(
                userId, "Test", "User", "4085550100",
                username + "@example.com",
                "123 Test Street", "San Jose", "CA", "95112"
        ));

        return userId;
    }

    private int createProduct(String name, int stock) {

        return productRepository.save(new Product(
                0, name, new BigDecimal("59.99"), categoryId,
                "Test description", "Adventure",
                stock, false, "test-game.jpg"
        )).getProductId();
    }

    private void addToCart(int userId, int productId, int quantity) {

        CartItem item = new CartItem();
        item.setUserId(userId);
        item.setProductId(productId);
        item.setQuantity(quantity);

        shoppingCartRepository.save(item);
    }

    private int stockOf(int productId) {
        return productRepository.findById(productId)
                .orElseThrow().getStock();
    }

    @Test
    void checkout_shouldReduceStockByQuantityOrdered() {

        int userId = createShopper("shopper");
        int first = createProduct("First Game", 5);
        int second = createProduct("Second Game", 3);
        int notOrdered = createProduct("Other Game", 9);

        addToCart(userId, first, 2);
        addToCart(userId, second, 3);

        orderService.checkout("shopper");

        assertEquals(3, stockOf(first));
        assertEquals(0, stockOf(second));
        assertEquals(9, stockOf(notOrdered));
        assertEquals(1, orderRepository.count());
        assertEquals(2, orderLineItemRepository.count());
        assertTrue(shoppingCartRepository.findByUserId(userId).isEmpty());
    }

    // One product is short, so the other one's stock must be put back
    @Test
    void checkout_shouldChangeNothingWhenOneProductIsShort() {

        int userId = createShopper("shopper");
        int enough = createProduct("Enough", 5);
        int tooFew = createProduct("Too Few", 1);

        addToCart(userId, enough, 2);
        addToCart(userId, tooFew, 2);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.checkout("shopper")
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals(5, stockOf(enough));
        assertEquals(1, stockOf(tooFew));
        assertEquals(0, orderRepository.count());
        assertEquals(0, orderLineItemRepository.count());
        assertEquals(2, shoppingCartRepository.findByUserId(userId).size());
    }

    // Eight shoppers, three copies: exactly three orders go through
    @Test
    void checkout_shouldNeverSellMoreThanTheStock() throws Exception {

        int product = createProduct("Last Copies", 3);

        for (int i = 0; i < 8; i++) {
            addToCart(createShopper("shopper" + i), product, 1);
        }

        ExecutorService pool = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();

        try {
            for (int i = 0; i < 8; i++) {
                String username = "shopper" + i;

                results.add(pool.submit(() -> {
                    start.await();

                    try {
                        orderService.checkout(username);
                        return true;
                    }
                    catch (ResponseStatusException e) {
                        assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
                        return false;
                    }
                }));
            }

            start.countDown();

            int placed = 0;

            for (Future<Boolean> result : results) {
                if (result.get(20, TimeUnit.SECONDS)) placed++;
            }

            assertEquals(3, placed);
        }
        finally {
            pool.shutdownNow();
        }

        assertEquals(0, stockOf(product));
        assertEquals(3, orderRepository.count());
    }

    // Removing one item leaves the shopper's other items, and everyone else's
    @Test
    void removeProduct_shouldDeleteOnlyThatShoppersItem() {

        int userId = createShopper("shopper");
        int otherId = createShopper("other");
        int first = createProduct("First Game", 5);
        int second = createProduct("Second Game", 5);

        addToCart(userId, first, 2);
        addToCart(userId, second, 1);
        addToCart(otherId, first, 1);

        ShoppingCart cart = shoppingCartService.removeProduct(userId, first);

        assertEquals(1, cart.getItems().size());
        assertTrue(cart.contains(second));
        assertEquals(1, shoppingCartRepository.findByUserId(otherId).size());
    }
}
