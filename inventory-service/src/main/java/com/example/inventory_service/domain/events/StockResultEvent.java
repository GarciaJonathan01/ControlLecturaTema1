package com.example.inventory_service.domain.events;

import java.util.UUID;

public class StockResultEvent {
    private UUID orderId;
    private boolean approved;
    private String reason;

    public StockResultEvent() {}

    public StockResultEvent(UUID orderId, boolean approved, String reason) {
        this.orderId = orderId;
        this.approved = approved;
        this.reason = reason;
    }

    public UUID getOrderId() { return orderId; }
    public boolean isApproved() { return approved; }
    public String getReason() { return reason; }

    public static StockResultEvent approved(UUID orderId) {
        return new StockResultEvent(orderId, true, null);
    }

    public static StockResultEvent rejected(UUID orderId, String reason) {
        return new StockResultEvent(orderId, false, reason);
    }
}
