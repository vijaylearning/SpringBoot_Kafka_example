package com.demo.common.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Order extends InventoryEvent {

//    @NotBlank(message = "Order ID cannot be blank")
    private String orderId;

    @NotBlank(message = "Product ID cannot be blank")
    private String productId;

    @NotBlank(message = "Customer ID cannot be blank")
    private String customerId;

    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderTimestamp;

    private String status;

    // Default constructor
    public Order() {
        this.orderTimestamp = LocalDateTime.now();
        this.status = "CREATED";
    }

    // Constructor with parameters
    public Order(String productId, String customerId, Integer quantity, BigDecimal price) {
        this();
        this.productId = productId;
        this.customerId = customerId;
        this.quantity = quantity;
        this.price = price;
    }

    // Getters and Setters
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public LocalDateTime getOrderTimestamp() {
        return orderTimestamp;
    }

    public void setOrderTimestamp(LocalDateTime orderTimestamp) {
        this.orderTimestamp = orderTimestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return price != null && quantity != null ? 
            price.multiply(BigDecimal.valueOf(quantity)) : BigDecimal.ZERO;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(orderId, order.orderId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId);
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + ""+
                ", productId='" + productId + "" +
                ", customerId='" + customerId + "" +
                ", quantity=" + quantity +
                ", price=" + price +
                ", orderTimestamp=" + orderTimestamp +
                ", status='" + status + "" +
                '}';
    }
}