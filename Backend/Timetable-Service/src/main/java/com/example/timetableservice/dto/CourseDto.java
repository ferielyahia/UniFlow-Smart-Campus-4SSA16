package com.example.timetableservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CourseDto(Long id, String title, String description, int credits, Map<String, Object> subject) {
}
