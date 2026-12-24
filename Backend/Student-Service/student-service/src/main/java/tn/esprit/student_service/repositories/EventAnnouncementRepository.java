package tn.esprit.student_service.repositories;

import tn.esprit.student_service.entities.EventAnnouncement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventAnnouncementRepository extends JpaRepository<EventAnnouncement, Long> {

    boolean existsByEventId(Long eventId);
}
