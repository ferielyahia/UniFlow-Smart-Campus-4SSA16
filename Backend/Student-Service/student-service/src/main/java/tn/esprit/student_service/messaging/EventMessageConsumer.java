package tn.esprit.student_service.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tn.esprit.student_service.entities.EventAnnouncement;
import tn.esprit.student_service.repositories.EventAnnouncementRepository;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class EventMessageConsumer {

    private final EventAnnouncementRepository announcementRepository;
    private final ObjectMapper objectMapper;

    @RabbitListener(queues = "${app.rabbitmq.queue}")
    public void receiveEventCreated(String payload) throws Exception {

        EventCreatedMessage message =
                objectMapper.readValue(payload, EventCreatedMessage.class);

        if (announcementRepository.existsByEventId(message.eventId())) {
            return;
        }

        EventAnnouncement announcement = EventAnnouncement.builder()
                .eventId(message.eventId())
                .title(message.title())
                .description(message.description())
                .location(message.location())
                .category(message.category())
                .startDate(message.startDate())
                .endDate(message.endDate())
                .capacity(message.capacity())
                .status(message.status())
                .organizerId(message.organizerId())
                .roomId(message.roomId())
                .receivedAt(LocalDateTime.now())
                .build();

        announcementRepository.save(announcement);
    }
}
