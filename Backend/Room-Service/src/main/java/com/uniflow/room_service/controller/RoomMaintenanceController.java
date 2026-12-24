package com.uniflow.room_service.controller;

import com.uniflow.room_service.entity.Room;
import com.uniflow.room_service.entity.RoomStatus;
import com.uniflow.room_service.producer.RoomEventProducer;
import com.uniflow.room_service.repository.RoomRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/rooms")
@Tag(name = "Maintenance", description = "Mise en maintenance d'une salle")
public class RoomMaintenanceController {

    private final RoomRepository roomRepository;
    private final RoomEventProducer producer;

    public RoomMaintenanceController(RoomRepository roomRepository, RoomEventProducer producer) {
        this.roomRepository = roomRepository;
        this.producer = producer;
    }

    @Operation(summary = "Mettre une salle en maintenance et replacer ses réservations (asynchrone)")
    @PutMapping("/{id}/maintenance")
    public Room startMaintenance(@PathVariable Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Salle introuvable : " + id));
        room.setStatus(RoomStatus.MAINTENANCE);
        roomRepository.save(room);
        producer.envoyerMaintenance(id);
        return room;
    }
}