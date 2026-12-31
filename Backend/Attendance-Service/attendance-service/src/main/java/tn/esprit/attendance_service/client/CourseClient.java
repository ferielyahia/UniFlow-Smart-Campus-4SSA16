package tn.esprit.attendance_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

@FeignClient(name = "course-service", url = "${services.course.url:http://localhost:8082}")
public interface CourseClient {

    @GetMapping("/api/assignments/teacher/{teacherId}")
    List<Map<String, Object>> byTeacher(@PathVariable("teacherId") Long teacherId);
}