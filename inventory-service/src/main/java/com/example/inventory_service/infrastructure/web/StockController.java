package com.example.inventory_service.infrastructure.web;

import com.example.inventory_service.application.dto.StockResponse;
import com.example.inventory_service.infrastructure.persistence.repository.JpaStockRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stock")
public class StockController {

    private final JpaStockRepository stockRepository;

    public StockController(JpaStockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<?> getStock(@PathVariable UUID productId) {
        return stockRepository.findById(productId)
                .map(s -> ResponseEntity.ok(new StockResponse(s.getProductId(), s.getAvailable())))
                .orElse(ResponseEntity.notFound().build());
    }
}
