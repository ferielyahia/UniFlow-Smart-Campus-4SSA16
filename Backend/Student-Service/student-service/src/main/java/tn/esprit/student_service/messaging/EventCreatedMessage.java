package tn.esprit.student_service.messaging;

import java.time.LocalDateTime;

public record EventCreatedMessage(
        Long eventId,
        String title,
        String description,
        String location,
        String category,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Integer capacity,
        String status,
        String organizerId,
        Long roomId
) {}
