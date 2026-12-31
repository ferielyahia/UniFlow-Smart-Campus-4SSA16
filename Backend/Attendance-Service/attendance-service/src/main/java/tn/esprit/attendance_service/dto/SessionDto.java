package tn.esprit.attendance_service.dto;

import java.time.LocalTime;

public record SessionDto(
        Long id,
        Long courseId,
        Long roomId,
        String teacherId,
        String sessionType,
        TimetableInfoDto timetable,
        TimeSlotDto timeSlot
) {

    public record TimetableInfoDto(
            Long id,
            String label,
            String groupName,
            String semester,
            String status
    ) {}

    public record TimeSlotDto(
            Long id,
            String dayOfWeek,
            LocalTime startTime,
            LocalTime endTime
    ) {}
}
