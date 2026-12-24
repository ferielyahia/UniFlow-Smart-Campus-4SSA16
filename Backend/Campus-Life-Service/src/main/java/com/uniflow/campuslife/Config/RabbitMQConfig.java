package com.uniflow.campuslife.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String EVENT_CREATED_QUEUE = "uniflow.event.created.queue";
    public static final String EVENT_CANCELLED_QUEUE = "uniflow.event.cancelled.queue";

    @Bean
    public Queue eventCreatedQueue() {
        return new Queue(EVENT_CREATED_QUEUE, true);
    }

    @Bean
    public Queue eventCancelledQueue() {
        return new Queue(EVENT_CANCELLED_QUEUE, true);
    }
}
