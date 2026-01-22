package com.example.order_service.infrastructure.messaging.consumer;

import com.example.order_service.domain.events.StockResultEvent;
import com.example.order_service.infrastructure.persistence.repository.JpaOrderRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class StockResultListener {

    private final JpaOrderRepository orderRepository;

    public StockResultListener(JpaOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    @RabbitListener(queues = "${app.rabbit.qStockResult}")
    public void handle(StockResultEvent event) {
        var order = orderRepository.findById(event.getOrderId())
                .orElse(null);

        if (order == null) return; // por seguridad

        if (event.isApproved()) {
            order.setStatus("CONFIRMED");
            order.setReason(null);
        } else {
            order.setStatus("CANCELLED");
            order.setReason(event.getReason() != null ? event.getReason() : "Stock rejected");
        }

        orderRepository.save(order);
    }
}
