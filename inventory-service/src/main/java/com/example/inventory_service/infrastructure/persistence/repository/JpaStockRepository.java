package com.example.inventory_service.infrastructure.persistence.repository;

import com.example.inventory_service.infrastructure.persistence.entity.ProductStockEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaStockRepository extends JpaRepository<ProductStockEntity, UUID> {}
