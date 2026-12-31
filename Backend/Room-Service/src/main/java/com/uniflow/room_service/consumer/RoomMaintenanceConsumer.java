package com.uniflow.room_service.consumer;

import com.uniflow.room_service.config.RabbitMQConfig;
import com.uniflow.room_service.entity.Reservation;
import com.uniflow.room_service.entity.ReservationStatus;
import com.uniflow.room_service.entity.Room;
import com.uniflow.room_service.repository.ReservationRepository;
import com.uniflow.room_service.repository.RoomRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class RoomMaintenanceConsumer {

    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    public RoomMaintenanceConsumer(RoomRepository roomRepository,
                                   ReservationRepository reservationRepository) {
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.MAINTENANCE_QUEUE)
    @Transactional
    public void traiterMaintenance(String message) {
        Long roomId = Long.parseLong(message.trim());
        Room broken = roomRepository.findById(roomId).orElse(null);
        if (broken == null) {
            System.out.println("Maintenance ignorée : salle introuvable " + roomId);
            return;
        }

        List<Reservation> affected =
                reservationRepository.findUpcomingActiveByRoom(roomId, LocalDate.now());

        System.out.println("===========================");
        System.out.println(" MAINTENANCE SALLE " + broken.getCode());
        System.out.println(" Réservations à replacer : " + affected.size());

        for (Reservation res : affected) {
            List<Room> candidates = roomRepository.findAvailableRooms(
                    broken.getCapacity(), res.getReservationDate(),
                    res.getStartTime(), res.getEndTime());

            if (!candidates.isEmpty()) {
                Room replacement = candidates.get(0);
                res.setRoom(replacement);
                System.out.println(" Réservation " + res.getId()
                        + " déplacée vers " + replacement.getCode());
            } else {
                res.setStatus(ReservationStatus.CANCELLED);
                System.out.println(" Réservation " + res.getId()
                        + " annulée (aucune salle de remplacement)");
            }
            reservationRepository.save(res);
        }
        System.out.println("===========================");
    }
}