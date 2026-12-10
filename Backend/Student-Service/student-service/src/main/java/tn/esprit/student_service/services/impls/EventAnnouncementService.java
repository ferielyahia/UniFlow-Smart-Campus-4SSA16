package tn.esprit.student_service.services.impls;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.student_service.entities.EventAnnouncement;
import tn.esprit.student_service.repositories.EventAnnouncementRepository;
import tn.esprit.student_service.services.IEventAnnouncementService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventAnnouncementService implements IEventAnnouncementService {

    private final EventAnnouncementRepository announcementRepository;

    @Override
    public List<EventAnnouncement> getAllAnnouncements() {
        return announcementRepository.findAll();
    }
}
