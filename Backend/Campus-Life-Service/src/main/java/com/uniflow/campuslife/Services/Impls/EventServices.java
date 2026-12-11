package com.uniflow.campuslife.Services.Impls;

import com.uniflow.campuslife.Domain.Event;
import com.uniflow.campuslife.Domain.EventStatus;
import com.uniflow.campuslife.Dto.ReservationDto;
import com.uniflow.campuslife.Dto.ReservationRequest;
import com.uniflow.campuslife.FeignClient.RoomClient;
import com.uniflow.campuslife.Repository.IEventRepository;
import com.uniflow.campuslife.Services.IEventServices;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventServices implements IEventServices {
    private final IEventRepository iEventRepo;
    private final RoomClient roomClient; // appel synchrone OpenFeign

    @Override
    public Event addEvent(Event event) {
        event.setStatus(EventStatus.PUBLISHED);

        // Salle optionnelle : réservation AVANT l'enregistrement de l'événement
        if (event.getRoomId() != null) {
            if (event.getOrganizerId() == null || event.getOrganizerId().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "organizerId obligatoire pour réserver une salle");
            }
            if (!event.getStartDate().toLocalDate().equals(event.getEndDate().toLocalDate())
                    || !event.getEndDate().isAfter(event.getStartDate())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Avec une salle, l'événement doit finir après son début, le même jour");
            }

            ReservationRequest request = new ReservationRequest(
                    event.getRoomId(),
                    event.getOrganizerId(),               // reservedBy
                    "Événement : " + event.getTitle(),    // purpose
                    event.getStartDate().toLocalDate(),   // reservationDate
                    event.getStartDate().toLocalTime(),   // startTime
                    event.getEndDate().toLocalTime());    // endTime

            // 201 → on continue ; 404 / 409 / 503 → exception → événement non publié
            ReservationDto reservation = roomClient.reserver(request);
            System.out.println("Salle réservée, réservation n° " + reservation.id());
        }
        return iEventRepo.save(event);
    }

    @Override
    public Event getEvent(Long id) {
        return iEventRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Événement introuvable"));
    }

    @Override
    public Event updateEvent(Long id, Event event) {
        Event existing = getEvent(id);
        existing.setTitle(event.getTitle());
        existing.setDescription(event.getDescription());
        existing.setLocation(event.getLocation());
        existing.setCategory(event.getCategory());
        existing.setCapacity(event.getCapacity());
        // Règle de gestion : la salle et les dates ne sont pas modifiables après publication
        return iEventRepo.save(existing);
    }

    @Override
    public void deleteEvent(Long id) {
        iEventRepo.deleteById(id);
    }

    @Override
    public List<Event> getAll() {
        return iEventRepo.findAll();
    }
}