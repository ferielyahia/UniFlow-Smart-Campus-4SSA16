package tn.esprit.attendance_service.dto;

import java.time.LocalDate;

public record StudentDto(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate dateOfBirth,
        String registrationNumber,
        String status
) {
}

