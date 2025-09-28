package com.demo.common.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.util.Objects;

public class InventoryEvent {

    private String eventId;
    private String orderId;
    private String productId;
    private Integer quantity;
    private String eventType; // RESERVE, RELEASE, CHECK
    private String status; // SUCCESS, FAILED, PENDING
    private String reason;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    public InventoryEvent() {
        this.timestamp = LocalDateTime.now();
    }

    public InventoryEvent(String orderId, String productId, Integer quantity, String eventType) {
        this();
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.eventType = eventType;
        this.status = "PENDING";
    }

    // Getters and Setters
    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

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

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InventoryEvent that = (InventoryEvent) o;
        return Objects.equals(eventId, that.eventId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eventId);
    }

    @Override
    public String toString() {
        return "InventoryEvent{" +
                "eventId='" + eventId + "" +
                ", orderId='" + orderId + "" +
                ", productId='" + productId + "" +
                ", quantity=" + quantity +
                ", eventType='" + eventType + "" +
                ", status='" + status + ""+
                ", reason='" + reason + ""+
                ", timestamp=" + timestamp +
                '}';
    }
}