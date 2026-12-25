package com.uniflow.campuslife.FeignClient;

import com.uniflow.campuslife.Dto.StudentDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "student-service")
public interface StudentClient {

    @GetMapping("/api/students/{id}")
    StudentDto findById(@PathVariable("id") Long id);
}
