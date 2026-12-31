package org.yearup.models;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

// Issue #30: Design and implement order line item entity
@Entity
@Table(name = "order_line_items")
public class OrderLineItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_line_item_id")
    private int orderLineItemId;

    @Column(name = "order_id", nullable = false)
    private int orderId;

    // Associate the order line item with its product
    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "sales_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal salesPrice;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "discount", precision = 10, scale = 2, nullable = false)
    private BigDecimal discount = BigDecimal.ZERO;

    public OrderLineItem() {
    }

    public int getOrderLineItemId() {
        return orderLineItemId;
    }

    public void setOrderLineItemId(int orderLineItemId) {
        this.orderLineItemId = orderLineItemId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public BigDecimal getSalesPrice() {
        return salesPrice;
    }

    public void setSalesPrice(BigDecimal salesPrice) {
        this.salesPrice = salesPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    // Worked out the same way as in the shopping cart
    public BigDecimal getLineTotal() {
        BigDecimal full = salesPrice.multiply(BigDecimal.valueOf(quantity));

        return full.subtract(full.multiply(discount))
                .setScale(2, RoundingMode.HALF_UP);
    }
}