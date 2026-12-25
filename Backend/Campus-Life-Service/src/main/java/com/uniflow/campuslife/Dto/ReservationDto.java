package com.uniflow.campuslife.Dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationDto(Long id, String reservedBy, String purpose,
                             LocalDate reservationDate, LocalTime startTime,
                             LocalTime endTime, String status) {
}
