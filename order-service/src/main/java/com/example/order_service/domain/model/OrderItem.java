package com.example.order_service.domain.model;

import java.util.UUID;

public record OrderItem(UUID productId, int quantity) {}
