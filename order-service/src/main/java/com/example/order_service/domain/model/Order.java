package com.example.order_service.domain.model;

import java.util.List;
import java.util.UUID;

public class Order {
    private UUID id;
    private List<OrderItem> items;
    private OrderStatus status;
    private String reason;

    public Order(UUID id, List<OrderItem> items, OrderStatus status, String reason) {
        this.id = id;
        this.items = items;
        this.status = status;
        this.reason = reason;
    }

    public static Order pending(UUID id, List<OrderItem> items) {
        return new Order(id, items, OrderStatus.PENDING, null);
    }

    public UUID getId() { return id; }
    public List<OrderItem> getItems() { return items; }
    public OrderStatus getStatus() { return status; }
    public String getReason() { return reason; }

    public void confirm() {
        this.status = OrderStatus.CONFIRMED;
        this.reason = null;
    }

    public void cancel(String reason) {
        this.status = OrderStatus.CANCELLED;
        this.reason = reason;
    }
}
