package com.example.timetableservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RoomDto(Long id, String code, String name, String building, Integer floor,
                      Integer capacity, String type, String status) {
}
