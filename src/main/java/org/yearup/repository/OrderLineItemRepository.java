package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.OrderLineItem;

import java.util.List;

// Issue #31: Implement order line item repository
@Repository
public interface OrderLineItemRepository extends JpaRepository<OrderLineItem, Integer> {

    // Retrieve all line items belonging to a specific order
    List<OrderLineItem> findByOrderId(int orderId);

    // Retrieve the line items of several orders at once
    List<OrderLineItem> findByOrderIdInOrderByOrderLineItemId(List<Integer> orderIds);
}