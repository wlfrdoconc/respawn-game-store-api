package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.models.*;
import org.yearup.repository.*;

import javax.sql.DataSource;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

// Issue #21: Verify checkout transaction rollback
@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:checkout-rollback-test",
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
class OrderCheckoutIntegrationTest {

    @Autowired
    private OrderService orderService;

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

    @Autowired
    private DataSource dataSource;

    @Test
    void checkout_shouldRollbackWhenCartClearingFails()
            throws Exception {

        // Ensure this test only runs against an in-memory H2 database
        try (var connection = dataSource.getConnection()) {
            assertTrue(connection.getMetaData().getURL()
                    .startsWith("jdbc:h2:mem:"));
        }

        // Arrange: Create test user
        User user = userRepository.save(
                new User(0, "rollback-user",
                        "test-password", "ROLE_USER")
        );

        int userId = user.getId();

        // Create shipping profile
        profileRepository.save(new Profile(
                userId,
                "Test",
                "User",
                "4085550100",
                "rollback@example.com",
                "123 Test Street",
                "San Jose",
                "CA",
                "95112"
        ));

        // Create category and product
        Category category = categoryRepository.save(
                new Category(0, "Games", "Test category")
        );

        Product product = productRepository.save(
                new Product(
                        0,
                        "Test Game",
                        new BigDecimal("59.99"),
                        category.getCategoryId(),
                        "Test description",
                        "Adventure",
                        50,
                        false,
                        "test-game.jpg"
                )
        );

        // Add product to shopping cart
        CartItem cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setProductId(product.getProductId());
        cartItem.setQuantity(2);

        CartItem savedCartItem =
                shoppingCartRepository.save(cartItem);

        long orderCount = orderRepository.count();
        long lineItemCount = orderLineItemRepository.count();

        JdbcTemplate jdbc = new JdbcTemplate(dataSource);

        // Introduce a test-only constraint that prevents cart deletion
        jdbc.execute("""
                CREATE TABLE checkout_guard (
                    cart_item_id INT PRIMARY KEY,
                    CONSTRAINT checkout_guard_fk
                    FOREIGN KEY (cart_item_id)
                    REFERENCES shopping_cart(cart_item_id)
                )
                """);

        try {
            jdbc.update(
                    "INSERT INTO checkout_guard VALUES (?)",
                    savedCartItem.getCartItemId()
            );

            // Act: Attempt checkout while cart deletion is blocked
            RuntimeException failure = assertThrows(
                    RuntimeException.class,
                    () -> orderService.checkout("rollback-user")
            );

            // Confirm the intended database constraint caused the failure
            Throwable cause = failure;

            while (cause.getCause() != null) {
                cause = cause.getCause();
            }

            assertTrue(cause.toString()
                    .toUpperCase().contains("CHECKOUT_GUARD"));

            // Assert: No incomplete orders remain
            assertEquals(orderCount, orderRepository.count());

            assertEquals(lineItemCount,
                    orderLineItemRepository.count());

            // Assert: The stock is put back
            assertEquals(50, productRepository
                    .findById(product.getProductId())
                    .orElseThrow().getStock());

            // Assert: Customer's cart is preserved
            assertEquals(1,
                    shoppingCartRepository.findByUserId(userId).size());

            assertEquals(2,
                    shoppingCartRepository.findByUserId(userId)
                            .get(0).getQuantity());

        } finally {
            // Remove the test-only constraint
            jdbc.execute("DROP TABLE checkout_guard");
        }
    }
}