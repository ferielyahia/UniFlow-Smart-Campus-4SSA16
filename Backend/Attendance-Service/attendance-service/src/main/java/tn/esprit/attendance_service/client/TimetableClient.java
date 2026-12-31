package tn.esprit.attendance_service.client;

import tn.esprit.attendance_service.dto.SessionDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "timetable-service",
        url = "${services.timetable.url}"
)
public interface TimetableClient {

    @GetMapping("/api/sessions/{id}")
    SessionDto getSessionById(@PathVariable("id") Long id);

}