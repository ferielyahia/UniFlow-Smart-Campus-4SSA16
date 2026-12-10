package com.uniflow.campuslife.Services.Impls;

import com.uniflow.campuslife.Domain.Event;
import com.uniflow.campuslife.Messaging.EventCreatedMessage;
import com.uniflow.campuslife.Messaging.EventMessageProducer;
import com.uniflow.campuslife.Repository.IEventRepository;
import com.uniflow.campuslife.Services.IEventServices;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventServices implements IEventServices {

    private final IEventRepository iEventRepo;
    private final EventMessageProducer eventMessageProducer;

    @Override
    public Event addEvent(Event event) {
        Event savedEvent = iEventRepo.save(event);

        EventCreatedMessage message = new EventCreatedMessage(
                savedEvent.getId(),
                savedEvent.getTitle(),
                savedEvent.getDescription(),
                savedEvent.getLocation(),
                savedEvent.getCategory() != null ? savedEvent.getCategory().name() : null,
                savedEvent.getStartDate(),
                savedEvent.getEndDate(),
                savedEvent.getCapacity(),
                savedEvent.getStatus() != null ? savedEvent.getStatus().name() : null,
                savedEvent.getOrganizerId(),
                savedEvent.getRoomId()
        );

        eventMessageProducer.publishEventCreated(message);

        return savedEvent;
    }

    @Override
    public Event getEvent(Long id) {
        return iEventRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Event not found"));
    }

    @Override
    public Event updateEvent(Long id, Event event) {
        event.setId(id);
        return iEventRepo.save(event);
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
