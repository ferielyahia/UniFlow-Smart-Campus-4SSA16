package tn.esprit.attendance_service.services;

import tn.esprit.attendance_service.client.CourseClient;
import tn.esprit.attendance_service.client.TimetableClient;
import tn.esprit.attendance_service.dto.SessionDto;
import tn.esprit.attendance_service.entities.AttendanceSheet;
import tn.esprit.attendance_service.repositories.AttendanceSheetRepository;

import feign.FeignException;
import feign.codec.DecodeException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
public class AttendanceSheetService {

    private final AttendanceSheetRepository attendanceSheetRepository;
    private final TimetableClient timetableClient;
    private final CourseClient courseClient;

    public AttendanceSheetService(
            AttendanceSheetRepository attendanceSheetRepository,
            TimetableClient timetableClient,
            CourseClient courseClient) {
        this.attendanceSheetRepository = attendanceSheetRepository;
        this.timetableClient = timetableClient;
        this.courseClient = courseClient;
    }

    public List<AttendanceSheet> getAllSheets() {
        return attendanceSheetRepository.findAll();
    }

    public AttendanceSheet getSheetById(Long id) {
        return attendanceSheetRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Attendance sheet not found with ID: " + id));
    }

    public AttendanceSheet createSheet(AttendanceSheet sheet) {

        verifySessionExists(sheet.getSessionId());

        // Attendance -> Course : l'enseignant doit avoir une affectation
        verifyTeacherAssigned(String.valueOf(sheet.getTeacherId()));

        if (attendanceSheetRepository.existsBySessionId(sheet.getSessionId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An attendance sheet already exists for this session");
        }

        if (sheet.getRecords() != null) {
            sheet.getRecords().forEach(record -> record.setSheet(sheet));
        }

        return attendanceSheetRepository.save(sheet);
    }

    public AttendanceSheet updateSheet(Long id, AttendanceSheet updatedSheet) {

        AttendanceSheet existingSheet = getSheetById(id);

        boolean sessionChanged = !Objects.equals(
                existingSheet.getSessionId(),
                updatedSheet.getSessionId());

        if (sessionChanged) {

            verifySessionExists(updatedSheet.getSessionId());

            if (attendanceSheetRepository.existsBySessionId(updatedSheet.getSessionId())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "An attendance sheet already exists for this session");
            }
        }

        verifyTeacherAssigned(String.valueOf(updatedSheet.getTeacherId()));

        existingSheet.setSessionId(updatedSheet.getSessionId());
        existingSheet.setTeacherId(updatedSheet.getTeacherId());
        existingSheet.setSheetDate(updatedSheet.getSheetDate());
        existingSheet.setStatus(updatedSheet.getStatus());

        return attendanceSheetRepository.save(existingSheet);
    }

    public void deleteSheet(Long id) {
        attendanceSheetRepository.delete(getSheetById(id));
    }

    // Communication synchrone avec Course Service (OpenFeign)
    private void verifyTeacherAssigned(String teacherId) {

        Long id;
        try {
            id = Long.valueOf(teacherId.trim());
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Teacher ID must be a number");
        }

        try {
            if (courseClient.byTeacher(id).isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Teacher " + id + " is not assigned to any course");
            }
        } catch (FeignException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Course Service is unavailable",
                    ex);
        }
    }

    // Communication synchrone avec Timetable (OpenFeign)
    private void verifySessionExists(Long sessionId) {

        if (sessionId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Session ID is required");
        }

        try {
            SessionDto session = timetableClient.getSessionById(sessionId);

            if (session == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Timetable Service returned an empty response");
            }

        } catch (FeignException.NotFound ex) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Session not found in Timetable Service: " + sessionId,
                    ex);

        } catch (DecodeException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid response received from Timetable Service",
                    ex);

        } catch (FeignException ex) {
            if (ex.status() == 409) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Timetable Service rejected the request",
                        ex);
            }
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Timetable Service is unavailable",
                    ex);
        }
    }
}