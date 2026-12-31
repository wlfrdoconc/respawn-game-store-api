package org.yearup.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.yearup.models.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Issue #32: Test order persistence
@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:order-test",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never"
})
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderLineItemRepository orderLineItemRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void saveOrder_shouldPersistOrderWithMultipleLineItems() {

        // Arrange: Create test user
        User user = new User(
                0, "checkout-test-user", "test-password", "ROLE_USER"
        );
        entityManager.persist(user);

        // Create test category
        Category category = new Category(
                0, "Video Games", "Test gaming category"
        );
        entityManager.persist(category);

        // Create test products
        Product product1 = new Product(
                0, "Elden Ring", new BigDecimal("59.99"),
                category.getCategoryId(), "RPG",
                "Action", 50, false, "elden-ring.jpg"
        );

        Product product2 = new Product(
                0, "Minecraft", new BigDecimal("26.95"),
                category.getCategoryId(), "Sandbox game",
                "Adventure", 50, false, "minecraft.jpg"
        );

        entityManager.persist(product1);
        entityManager.persist(product2);

        // Create order
        LocalDateTime orderDate = LocalDateTime.of(
                2026, 12, 29, 10, 0
        );

        Order order = new Order();
        order.setUserId(user.getId());
        order.setDate(orderDate);
        order.setAddress("123 Main Street");
        order.setCity("Milpitas");
        order.setState("CA");
        order.setZip("95035");
        order.setShippingAmount(new BigDecimal("0.00"));
        order.setTaxAmount(new BigDecimal("10.65"));

        Order savedOrder = orderRepository.save(order);
        int orderId = savedOrder.getOrderId();

        // Create first line item
        OrderLineItem item1 = new OrderLineItem();
        item1.setOrderId(orderId);
        item1.setProduct(product1);
        item1.setQuantity(2);
        item1.setSalesPrice(product1.getPrice());
        item1.setDiscount(new BigDecimal("0.00"));

        // Create second line item
        OrderLineItem item2 = new OrderLineItem();
        item2.setOrderId(orderId);
        item2.setProduct(product2);
        item2.setQuantity(1);
        item2.setSalesPrice(product2.getPrice());
        item2.setDiscount(new BigDecimal("0.00"));

        orderLineItemRepository.saveAll(List.of(item1, item2));

        // Flush changes and clear the persistence context
        entityManager.flush();
        entityManager.clear();

        // Act: Retrieve records from the database
        Order actualOrder = orderRepository.findById(orderId)
                .orElseThrow();

        List<OrderLineItem> actualItems =
                orderLineItemRepository.findByOrderId(orderId);

        // Assert: Verify order information
        assertEquals(user.getId(), actualOrder.getUserId());
        assertEquals(orderDate, actualOrder.getDate());
        assertEquals("123 Main Street", actualOrder.getAddress());
        assertEquals("Milpitas", actualOrder.getCity());
        assertEquals("CA", actualOrder.getState());
        assertEquals("95035", actualOrder.getZip());
        assertEquals(new BigDecimal("0.00"),
                actualOrder.getShippingAmount());
        assertEquals(new BigDecimal("10.65"),
                actualOrder.getTaxAmount());

        assertEquals(1,
                orderRepository.findByUserId(user.getId()).size());

        // Verify both line items were persisted
        assertEquals(2, actualItems.size());

        OrderLineItem actualItem1 = actualItems.stream()
                .filter(item -> item.getProduct().getProductId()
                        == product1.getProductId())
                .findFirst()
                .orElseThrow();

        OrderLineItem actualItem2 = actualItems.stream()
                .filter(item -> item.getProduct().getProductId()
                        == product2.getProductId())
                .findFirst()
                .orElseThrow();

        assertEquals(orderId, actualItem1.getOrderId());
        assertEquals(2, actualItem1.getQuantity());
        assertEquals(new BigDecimal("59.99"),
                actualItem1.getSalesPrice());
        assertEquals(new BigDecimal("0.00"),
                actualItem1.getDiscount());

        assertEquals(orderId, actualItem2.getOrderId());
        assertEquals(1, actualItem2.getQuantity());
        assertEquals(new BigDecimal("26.95"),
                actualItem2.getSalesPrice());
        assertEquals(new BigDecimal("0.00"),
                actualItem2.getDiscount());
    }

    // Order history: only the user's own orders, newest first
    @Test
    void findOrderHistory_shouldReturnOwnOrdersNewestFirst() {

        LocalDateTime morning = LocalDateTime.of(2026, 12, 29, 10, 0);

        int oldest = saveOrder(1, morning.minusDays(3));
        int newest = saveOrder(1, morning);
        int middle = saveOrder(1, morning.minusDays(1));
        int sameTimeButLater = saveOrder(1, morning);
        saveOrder(2, morning.plusDays(1));

        entityManager.flush();
        entityManager.clear();

        List<Integer> actual = orderRepository
                .findByUserIdOrderByDateDescOrderIdDesc(1)
                .stream()
                .map(Order::getOrderId)
                .toList();

        assertEquals(
                List.of(sameTimeButLater, newest, middle, oldest), actual);
    }

    private int saveOrder(int userId, LocalDateTime date) {

        Order order = new Order();
        order.setUserId(userId);
        order.setDate(date);
        order.setAddress("123 Main Street");
        order.setCity("Milpitas");
        order.setState("CA");
        order.setZip("95035");

        return orderRepository.save(order).getOrderId();
    }
}
