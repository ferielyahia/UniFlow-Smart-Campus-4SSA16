package tn.esprit.attendance_service.client;

import tn.esprit.attendance_service.dto.StudentDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "student-service",
        url = "${services.student.url}"
)
public interface StudentClient {

    @GetMapping("/api/students/{id}")
    StudentDto getStudentById(@PathVariable("id") Long id);

}
