package com.example.inventory_service.infrastructure.messaging.consumer;

import com.example.inventory_service.domain.events.OrderCreatedEvent;
import com.example.inventory_service.domain.events.StockResultEvent;
import com.example.inventory_service.infrastructure.persistence.repository.JpaStockRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderCreatedListener {

    private final JpaStockRepository stockRepository;
    private final RabbitTemplate rabbitTemplate;

    @Value("${app.rabbit.exchange}")
    private String exchange;

    @Value("${app.rabbit.rkStockResult}")
    private String rkStockResult;

    public OrderCreatedListener(JpaStockRepository stockRepository, RabbitTemplate rabbitTemplate) {
        this.stockRepository = stockRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    @RabbitListener(queues = "${app.rabbit.qOrderCreated}")
    public void handle(OrderCreatedEvent event) {

        // 1) Validar stock
        for (var item : event.getItems()) {
            var stockOpt = stockRepository.findById(item.getProductId());
            if (stockOpt.isEmpty()) {
                publish(StockResultEvent.rejected(event.getOrderId(),
                        "Producto sin stock registrado: " + item.getProductId()));
                return;
            }
            if (stockOpt.get().getAvailable() < item.getQuantity()) {
                publish(StockResultEvent.rejected(event.getOrderId(),
                        "No hay stock suficiente para: " + item.getProductId()));
                return;
            }
        }

        // 2) Descontar stock (reserva)
        for (var item : event.getItems()) {
            var stock = stockRepository.findById(item.getProductId()).orElseThrow();
            stock.setAvailable(stock.getAvailable() - item.getQuantity());
            stockRepository.save(stock);
        }

        publish(StockResultEvent.approved(event.getOrderId()));
    }

    private void publish(StockResultEvent result) {
        rabbitTemplate.convertAndSend(exchange, rkStockResult, result);
    }
}
