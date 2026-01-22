package com.example.inventory_service.domain.events;

import java.util.List;
import java.util.UUID;

public class OrderCreatedEvent {
    private UUID orderId;
    private List<Item> items;

    public OrderCreatedEvent() {}

    public OrderCreatedEvent(UUID orderId, List<Item> items) {
        this.orderId = orderId;
        this.items = items;
    }

    public UUID getOrderId() { return orderId; }
    public List<Item> getItems() { return items; }

    public static class Item {
        private UUID productId;
        private int quantity;

        public Item() {}

        public Item(UUID productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }

        public UUID getProductId() { return productId; }
        public int getQuantity() { return quantity; }
    }
}

