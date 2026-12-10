package tn.esprit.student_service.messaging;

import java.time.LocalDate;

public record EventCreatedMessage(
        Long eventId,
        String title,
        String description,
        String location,
        String category,
        LocalDate startDate,
        LocalDate endDate,
        Integer capacity,
        String status,
        String organizerId,
        Long roomId
) {}
