package com.uniflow.campuslife.Dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationRequest(Long roomId,
                                 String reservedBy,
                                 String purpose,
                                 LocalDate reservationDate,
                                 LocalTime startTime,
                                 LocalTime endTime) {
}
