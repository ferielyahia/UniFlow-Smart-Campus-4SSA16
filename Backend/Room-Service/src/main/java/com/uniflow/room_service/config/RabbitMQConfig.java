package com.uniflow.room_service.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String MAINTENANCE_QUEUE = "roomMaintenanceQueue";

    @Bean
    public Queue roomMaintenanceQueue() {
        return new Queue(MAINTENANCE_QUEUE, true);
    }
}
