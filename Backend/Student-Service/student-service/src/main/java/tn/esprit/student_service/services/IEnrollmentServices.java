package tn.esprit.student_service.services;

import tn.esprit.student_service.entities.Enrollment;

import java.util.List;
import java.util.Optional;

public interface IEnrollmentServices {

    Enrollment addEnrollment(Enrollment enrollment);

    List<Enrollment> getAllEnrollments();

    Optional<Enrollment> getEnrollmentById(Long id);

    Enrollment updateEnrollment(Long id, Enrollment enrollment);

    void deleteEnrollment(Long id);
}