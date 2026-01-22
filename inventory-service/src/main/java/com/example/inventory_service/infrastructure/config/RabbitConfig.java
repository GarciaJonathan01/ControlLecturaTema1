package com.example.inventory_service.infrastructure.config;

import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${app.rabbit.exchange}")
    private String exchange;

    @Value("${app.rabbit.qOrderCreated}")
    private String qOrderCreated;

    @Value("${app.rabbit.qStockResult}")
    private String qStockResult;

    @Value("${app.rabbit.rkOrderCreated}")
    private String rkOrderCreated;

    @Value("${app.rabbit.rkStockResult}")
    private String rkStockResult;

    @Bean
    public TopicExchange ordersExchange() {
        return new TopicExchange(exchange, true, false);
    }

    @Bean
    public Queue orderCreatedQueue() {
        return QueueBuilder.durable(qOrderCreated).build();
    }

    @Bean
    public Queue stockResultQueue() {
        return QueueBuilder.durable(qStockResult).build();
    }

    @Bean
    public Binding bindOrderCreated(TopicExchange ordersExchange, Queue orderCreatedQueue) {
        return BindingBuilder.bind(orderCreatedQueue).to(ordersExchange).with(rkOrderCreated);
    }

    @Bean
    public Binding bindStockResult(TopicExchange ordersExchange, Queue stockResultQueue) {
        return BindingBuilder.bind(stockResultQueue).to(ordersExchange).with(rkStockResult);
    }
}
