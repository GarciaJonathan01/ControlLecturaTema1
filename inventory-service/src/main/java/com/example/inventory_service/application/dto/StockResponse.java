package com.example.inventory_service.application.dto;

import java.util.UUID;

public class StockResponse {
    private UUID productId;
    private int available;

    public StockResponse() {}

    public StockResponse(UUID productId, int available) {
        this.productId = productId;
        this.available = available;
    }

    public UUID getProductId() { return productId; }
    public int getAvailable() { return available; }
}
