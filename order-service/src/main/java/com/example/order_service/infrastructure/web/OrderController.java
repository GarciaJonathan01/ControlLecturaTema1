package com.example.order_service.infrastructure.web;

import com.example.order_service.application.dto.CreateOrderRequest;
import com.example.order_service.domain.events.OrderCreatedEvent;
import com.example.order_service.infrastructure.messaging.publisher.OrderPublisher;
import com.example.order_service.infrastructure.persistence.entity.OrderEntity;
import com.example.order_service.infrastructure.persistence.entity.OrderItemEntity;
import com.example.order_service.infrastructure.persistence.repository.JpaOrderRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final JpaOrderRepository jpaOrderRepository;
    private final OrderPublisher orderPublisher;

    public OrderController(JpaOrderRepository jpaOrderRepository, OrderPublisher orderPublisher) {
        this.jpaOrderRepository = jpaOrderRepository;
        this.orderPublisher = orderPublisher;
    }

    @Transactional
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateOrderRequest request) {

        OrderEntity entity = new OrderEntity();
        entity.setStatus("PENDING");
        entity.setReason(null);

        for (var i : request.getItems()) {
            OrderItemEntity it = new OrderItemEntity();
            it.setProductId(i.getProductId());
            it.setQuantity(i.getQuantity());
            entity.addItem(it);
        }

        OrderEntity saved = jpaOrderRepository.save(entity);

        // Publicar con el ID ya generado
        UUID orderId = saved.getId();

        var eventItems = request.getItems().stream()
                .map(i -> new OrderCreatedEvent.Item(i.getProductId(), i.getQuantity()))
                .toList();

        orderPublisher.publishOrderCreated(new OrderCreatedEvent(orderId, eventItems));

        return ResponseEntity.ok(new ApiOrderResponse(orderId, null, "PENDING"));
    }


    public record ApiOrderResponse(UUID id, String reason, String status) {}

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable("id") java.util.UUID id) {
        return jpaOrderRepository.findById(id)
                .map(o -> ResponseEntity.ok(new ApiOrderResponse(o.getId(), o.getReason(), o.getStatus())))
                .orElse(ResponseEntity.notFound().build());
    }

}
