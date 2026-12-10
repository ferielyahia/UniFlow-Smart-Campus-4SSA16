package tn.esprit.student_service.services;

import tn.esprit.student_service.entities.EventAnnouncement;
import java.util.List;

public interface IEventAnnouncementService {
    List<EventAnnouncement> getAllAnnouncements();
}
