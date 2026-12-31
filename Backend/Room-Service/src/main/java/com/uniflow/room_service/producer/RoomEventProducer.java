package com.uniflow.room_service.producer;

import com.uniflow.room_service.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class RoomEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public RoomEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerMaintenance(Long roomId) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.MAINTENANCE_QUEUE, String.valueOf(roomId));
        System.out.println("Maintenance envoyée à RabbitMQ pour la salle : " + roomId);
    }
}
