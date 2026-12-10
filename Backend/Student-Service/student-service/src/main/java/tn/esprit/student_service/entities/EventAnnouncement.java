package tn.esprit.student_service.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "event_announcements",
       uniqueConstraints = @UniqueConstraint(columnNames = "eventId"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventAnnouncement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long eventId;

    private String title;

    @Column(length = 2000)
    private String description;

    private String location;

    private String category;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer capacity;

    private String status;

    private String organizerId;

    private Long roomId;

    private LocalDateTime receivedAt;
}
