package com.uniflow.campuslife.Services.Impls;

import com.uniflow.campuslife.Domain.Event;
import com.uniflow.campuslife.Domain.EventStatus;
import com.uniflow.campuslife.Dto.ReservationDto;
import com.uniflow.campuslife.Dto.ReservationRequest;
import com.uniflow.campuslife.FeignClient.RoomClient;
import com.uniflow.campuslife.Messaging.EventCreatedMessage;
import com.uniflow.campuslife.Messaging.EventMessageProducer;
import com.uniflow.campuslife.Repository.IEventRepository;
import com.uniflow.campuslife.Services.IEventServices;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.uniflow.campuslife.Domain.RegistrationStatus;
import com.uniflow.campuslife.Repository.IRegistrationRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventServices implements IEventServices {
    private final IEventRepository iEventRepo;
    private final IRegistrationRepository iRegistrationRepo;
    private final RoomClient roomClient;                       // synchrone
    private final EventMessageProducer eventMessageProducer;   // asynchrone

    @Override
    public Event addEvent(Event event) {
        event.setId(null);
        event.setReservationId(null);
        event.setStatus(EventStatus.PUBLISHED);

        if (event.getRoomId() != null) {
            if (event.getOrganizerId() == null || event.getOrganizerId().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "organizerId obligatoire pour réserver une salle");
            }
            if (!event.getStartDate().toLocalDate().equals(event.getEndDate().toLocalDate())
                    || !event.getEndDate().isAfter(event.getStartDate())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "L'événement doit finir après son début, le même jour");
            }
            ReservationDto reservation = roomClient.reserver(new ReservationRequest(
                    event.getRoomId(),
                    event.getOrganizerId(),
                    "Événement : " + event.getTitle(),
                    event.getStartDate().toLocalDate(),
                    event.getStartDate().toLocalTime(),
                    event.getEndDate().toLocalTime()));
            event.setReservationId(reservation.id());
        }

        Event saved = iEventRepo.save(event);
        eventMessageProducer.publishEventCreated(new EventCreatedMessage(
                saved.getId(), saved.getTitle(), saved.getDescription(), saved.getLocation(),
                saved.getCategory() != null ? saved.getCategory().name() : null,
                saved.getStartDate(), saved.getEndDate(), saved.getCapacity(),
                saved.getStatus().name(), saved.getOrganizerId(), saved.getRoomId()));
        return saved;
    }

    @Override
    public Event cancelEvent(Long id) {
        Event event = getEvent(id);
        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Seul un événement publié peut être annulé");
        }
        event.setStatus(EventStatus.CANCELLED);
        Event saved = iEventRepo.save(event);

        // Annuler les inscriptions liées
        if (saved.getRegistrations() != null) {
            System.out.println("Inscriptions à annuler : " + saved.getRegistrations().size());
            saved.getRegistrations().forEach(r -> r.setStatus(RegistrationStatus.CANCELLED));
            iRegistrationRepo.saveAll(saved.getRegistrations());
        }

        if (saved.getReservationId() != null) {
            eventMessageProducer.publishEventCancelled(saved.getReservationId());
        }
        return saved;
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
        return iEventRepo.save(existing);
    }

    @Override
    public void deleteEvent(Long id) {
        Event event = getEvent(id);
        Long reservationId = event.getStatus() == EventStatus.PUBLISHED ? event.getReservationId() : null;
        iEventRepo.delete(event);
        if (reservationId != null) {
            eventMessageProducer.publishEventCancelled(reservationId);
        }
    }

    @Override
    public List<Event> getAll() {
        return iEventRepo.findAll();
    }
}