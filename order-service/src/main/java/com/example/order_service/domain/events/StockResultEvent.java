package com.example.order_service.domain.events;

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
}
