package tn.esprit.student_service.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.student_service.entities.EventAnnouncement;
import tn.esprit.student_service.services.IEventAnnouncementService;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class EventAnnouncementController {

    private final IEventAnnouncementService announcementService;

    @GetMapping
    public List<EventAnnouncement> getAllAnnouncements() {
        return announcementService.getAllAnnouncements();
    }
}
