package com.uniflow.room_service.consumer;

import com.uniflow.room_service.config.RabbitMQConfig;
import com.uniflow.room_service.service.ReservationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class EventCancelledConsumer {

    private final ReservationService reservationService;

    public EventCancelledConsumer(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @RabbitListener(queues = RabbitMQConfig.EVENT_CANCELLED_QUEUE)
    public void recevoirAnnulation(String reservationId) {
        try {
            reservationService.cancel(Long.parseLong(reservationId));
            System.out.println("Salle libérée, réservation n° " + reservationId);
        } catch (RuntimeException e) {
            System.out.println("Annulation impossible : " + e.getMessage());
        }
    }
}