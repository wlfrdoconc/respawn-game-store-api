package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.Order;

import java.util.List;

// Issue #31: Implement order repository
@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    // Retrieve all orders belonging to a specific user
    List<Order> findByUserId(int userId);

    // The same orders, newest first
    List<Order> findByUserIdOrderByDateDescOrderIdDesc(int userId);
}