package com.demo.common.model;

public enum OrderStatus {
    CREATED("Order created"),
    VALIDATED("Order validated"),
    INVENTORY_RESERVED("Inventory reserved"),
    INVENTORY_INSUFFICIENT("Insufficient inventory"),
    PAYMENT_PROCESSED("Payment processed"), 
    PAYMENT_FAILED("Payment failed"),
    SHIPPED("Order shipped"),
    DELIVERED("Order delivered"),
    CANCELLED("Order cancelled"),
    COMPLETED("Order completed");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}