package com.example.inventory_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "product_stock")
public class ProductStockEntity {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID productId;

    @Column(nullable = false)
    private int available;

    public ProductStockEntity() {}

    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }

    public int getAvailable() { return available; }
    public void setAvailable(int available) { this.available = available; }
}
