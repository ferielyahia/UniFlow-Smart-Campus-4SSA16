
package com.uniflow.room_service.controller;

import com.uniflow.room_service.entity.Room;
import com.uniflow.room_service.service.RoomService;
import com.uniflow.room_service.client.StudentClient;
import com.uniflow.room_service.dto.StudentDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@Tag(name = "Rooms", description = "Gestion des salles")
public class RoomController {

    private final RoomService roomService;
    private final StudentClient studentClient;

    public RoomController(RoomService roomService, StudentClient studentClient) {
        this.roomService = roomService;
        this.studentClient = studentClient;
    }

    @Operation(summary = "Lister toutes les salles")
    @ApiResponse(responseCode = "200", description = "Liste des salles")
    @GetMapping
    public List<Room> getAll() {
        return roomService.findAll();
    }

    @Operation(summary = "Récupérer une salle par ID")
    @ApiResponse(responseCode = "200", description = "Salle trouvée")
    @ApiResponse(responseCode = "404", description = "Salle introuvable")
    @GetMapping("/{id}")
    public Room getById(@PathVariable Long id) {
        return roomService.findById(id);
    }

    @Operation(summary = "Créer une salle")
    @ApiResponse(responseCode = "201", description = "Salle créée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "409", description = "Code de salle déjà utilisé")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Room create(@Valid @RequestBody Room room) {
        return roomService.create(room);
    }

    @Operation(summary = "Modifier une salle")
    @ApiResponse(responseCode = "200", description = "Salle modifiée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Salle introuvable")
    @ApiResponse(responseCode = "409", description = "Code de salle déjà utilisé")
    @PutMapping("/{id}")
    public Room update(@PathVariable Long id, @Valid @RequestBody Room room) {
        return roomService.update(id, room);
    }

    @Operation(summary = "Supprimer une salle")
    @ApiResponse(responseCode = "204", description = "Salle supprimée")
    @ApiResponse(responseCode = "404", description = "Salle introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        roomService.delete(id);
    }

    @Operation(summary = "Récupérer un étudiant via Student-Service avec OpenFeign")
    @ApiResponse(responseCode = "200", description = "Étudiant trouvé")
    @ApiResponse(responseCode = "404", description = "Étudiant introuvable")
    @GetMapping("/students/{id}")
    public StudentDto getStudentById(@PathVariable Long id) {
        return studentClient.getStudentById(id);
    }
}
