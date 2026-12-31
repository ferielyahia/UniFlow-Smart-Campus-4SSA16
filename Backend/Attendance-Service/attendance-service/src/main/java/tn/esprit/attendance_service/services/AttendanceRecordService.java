
package tn.esprit.attendance_service.services;

import tn.esprit.attendance_service.client.StudentClient;
import tn.esprit.attendance_service.client.TimetableClient;
import tn.esprit.attendance_service.dto.StudentDto;
import tn.esprit.attendance_service.dto.SessionDto;
import tn.esprit.attendance_service.entities.AttendanceRecord;
import tn.esprit.attendance_service.entities.AttendanceSheet;
import tn.esprit.attendance_service.repositories.AttendanceRecordRepository;
import tn.esprit.attendance_service.repositories.AttendanceSheetRepository;

import feign.FeignException;
import feign.codec.DecodeException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class AttendanceRecordService {

    private final AttendanceRecordRepository recordRepository;
    private final AttendanceSheetRepository sheetRepository;
    private final StudentClient studentClient;
    private final TimetableClient timetableClient;

    public AttendanceRecordService(
            AttendanceRecordRepository recordRepository,
            AttendanceSheetRepository sheetRepository,
            StudentClient studentClient,
            TimetableClient timetableClient) {

        this.recordRepository = recordRepository;
        this.sheetRepository = sheetRepository;
        this.studentClient = studentClient;
        this.timetableClient = timetableClient;
    }

    public List<AttendanceRecord> getAllRecords() {
        return recordRepository.findAll();
    }

    public AttendanceRecord getRecordById(Long id) {
        return recordRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Attendance record not found: " + id
                ));
    }

    public List<AttendanceRecord> getRecordsBySheetId(Long sheetId) {

        sheetRepository.findById(sheetId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Attendance sheet not found: " + sheetId
                ));

        return recordRepository.findBySheet_Id(sheetId);
    }

    // Create record: Attendance -> Student + Timetable
    public AttendanceRecord createRecord(
            Long sheetId, AttendanceRecord record) {

        AttendanceSheet sheet = sheetRepository.findById(sheetId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Attendance sheet not found: " + sheetId
                ));

        if (record.getStudentId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student ID is required"
            );
        }

        if (recordRepository.existsBySheet_IdAndStudentId(
                sheetId, record.getStudentId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student already has a record in this sheet"
            );
        }

        // Verify the session through Timetable
        verifySessionExists(sheet.getSessionId());

        // Verify the student through Student Service
        verifyStudentExists(record.getStudentId());

        record.setId(null);
        record.setSheet(sheet);

        return recordRepository.save(record);
    }

    // Update record: verify both remote services
    public AttendanceRecord updateRecord(
            Long id, AttendanceRecord updatedRecord) {

        AttendanceRecord existingRecord = getRecordById(id);

        Long sheetId = existingRecord.getSheet().getId();

        if (updatedRecord.getStudentId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student ID is required"
            );
        }

        boolean studentChanged = !Objects.equals(
                existingRecord.getStudentId(),
                updatedRecord.getStudentId()
        );

        if (studentChanged &&
                recordRepository.existsBySheet_IdAndStudentId(
                        sheetId, updatedRecord.getStudentId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student already has a record in this sheet"
            );
        }

        // Verify the session through Timetable
        verifySessionExists(existingRecord.getSheet().getSessionId());

        // Verify the student through Student Service
        verifyStudentExists(updatedRecord.getStudentId());

        existingRecord.setStudentId(updatedRecord.getStudentId());
        existingRecord.setStatus(updatedRecord.getStatus());
        existingRecord.setRemark(updatedRecord.getRemark());

        return recordRepository.save(existingRecord);
    }

    public void deleteRecord(Long id) {
        AttendanceRecord existingRecord = getRecordById(id);
        recordRepository.delete(existingRecord);
    }

    // Student verification
    private void verifyStudentExists(Long studentId) {

        try {
            StudentDto student = studentClient.getStudentById(studentId);

            if (student == null || student.id() == null
                    || !studentId.equals(student.id())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Invalid response from Student Service"
                );
            }

        } catch (FeignException.NotFound ex) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Student not found: " + studentId,
                    ex
            );

        } catch (DecodeException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid Student Service response",
                    ex
            );

        } catch (FeignException ex) {

            if (ex.status() == 409) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Student Service rejected the request",
                        ex
                );
            }

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Student Service is unavailable",
                    ex
            );
        }
    }

    // Timetable verification
    private void verifySessionExists(Long sessionId) {

        if (sessionId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Session ID is required"
            );
        }

        try {
            SessionDto session = timetableClient.getSessionById(sessionId);

            if (session == null || session.id() == null
                    || !sessionId.equals(session.id())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Invalid response from Timetable Service"
                );
            }

        } catch (FeignException.NotFound ex) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Session not found: " + sessionId,
                    ex
            );

        } catch (DecodeException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid Timetable Service response",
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
