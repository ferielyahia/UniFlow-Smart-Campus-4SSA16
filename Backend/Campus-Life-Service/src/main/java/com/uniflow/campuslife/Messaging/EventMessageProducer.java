package com.uniflow.campuslife.Messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class EventMessageProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.rabbitmq.exchange}")
    private String exchange;

    @Value("${app.rabbitmq.routing-key}")
    private String routingKey;

    public void publishEventCreated(EventCreatedMessage message) {
        String json = objectMapper.writeValueAsString(message);
        rabbitTemplate.convertAndSend(exchange, routingKey, json);
    }

    public void publishEventCancelled(Long reservationId) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.EVENT_CANCELLED_QUEUE,
                String.valueOf(reservationId));
    }
}