
package tn.esprit.attendance_service.services;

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

    // Constructor injection
    public AttendanceSheetService(
            AttendanceSheetRepository attendanceSheetRepository,
            TimetableClient timetableClient) {
        this.attendanceSheetRepository = attendanceSheetRepository;
        this.timetableClient = timetableClient;
    }

    // Get all attendance sheets
    public List<AttendanceSheet> getAllSheets() {
        return attendanceSheetRepository.findAll();
    }

    // Get an attendance sheet by ID
    public AttendanceSheet getSheetById(Long id) {
        return attendanceSheetRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Attendance sheet not found with ID: " + id
                ));
    }

    // Create a new attendance sheet
    public AttendanceSheet createSheet(AttendanceSheet sheet) {

        // Verify that the session exists in Timetable Service
        verifySessionExists(sheet.getSessionId());

        // Check local uniqueness
        if (attendanceSheetRepository.existsBySessionId(sheet.getSessionId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An attendance sheet already exists for this session"
            );
        }

        // Associate every attendance record with its parent sheet
        if (sheet.getRecords() != null) {
            sheet.getRecords().forEach(record -> record.setSheet(sheet));
        }

        return attendanceSheetRepository.save(sheet);
    }

    // Update an existing attendance sheet
    public AttendanceSheet updateSheet(Long id, AttendanceSheet updatedSheet) {

        AttendanceSheet existingSheet = getSheetById(id);

        boolean sessionChanged = !Objects.equals(
                existingSheet.getSessionId(),
                updatedSheet.getSessionId()
        );

        if (sessionChanged) {

            // Verify the new session in Timetable
            verifySessionExists(updatedSheet.getSessionId());

            if (attendanceSheetRepository.existsBySessionId(updatedSheet.getSessionId())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "An attendance sheet already exists for this session"
                );
            }
        }

        existingSheet.setSessionId(updatedSheet.getSessionId());
        existingSheet.setTeacherId(updatedSheet.getTeacherId());
        existingSheet.setSheetDate(updatedSheet.getSheetDate());
        existingSheet.setStatus(updatedSheet.getStatus());

        return attendanceSheetRepository.save(existingSheet);
    }

    // Delete an attendance sheet
    public void deleteSheet(Long id) {

        AttendanceSheet existingSheet = getSheetById(id);

        attendanceSheetRepository.delete(existingSheet);
    }

    // Synchronous communication with Timetable using OpenFeign
    private void verifySessionExists(Long sessionId) {

        if (sessionId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Session ID is required"
            );
        }

        try {
            SessionDto session = timetableClient.getSessionById(sessionId);

            if (session == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Timetable Service returned an empty response"
                );
            }

        } catch (FeignException.NotFound ex) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Session not found in Timetable Service: " + sessionId,
                    ex
            );

        } catch (DecodeException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid response received from Timetable Service",
                    ex
            );

        } catch (FeignException ex) {

            if (ex.status() == 409) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Timetable Service rejected the request",
                        ex
                );
            }

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Timetable Service is unavailable",
                    ex
            );
        }
    }
}
