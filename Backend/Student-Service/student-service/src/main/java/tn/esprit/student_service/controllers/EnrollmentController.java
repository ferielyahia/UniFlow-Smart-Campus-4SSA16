package tn.esprit.student_service.controllers;

import tn.esprit.student_service.entities.Enrollment;
import tn.esprit.student_service.services.impls.EnrollmentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    // Ajouter une inscription
    @PostMapping
    public ResponseEntity<Enrollment> addEnrollment(
            @RequestBody Enrollment enrollment) {

        Enrollment savedEnrollment =
                enrollmentService.addEnrollment(enrollment);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedEnrollment);
    }

    // Récupérer toutes les inscriptions
    @GetMapping
    public List<Enrollment> getAllEnrollments() {
        return enrollmentService.getAllEnrollments();
    }

    // Récupérer une inscription par ID
    @GetMapping("/{id}")
    public ResponseEntity<Enrollment> getEnrollmentById(
            @PathVariable Long id) {

        Optional<Enrollment> enrollment =
                enrollmentService.getEnrollmentById(id);

        if (enrollment.isPresent()) {
            return ResponseEntity.ok(enrollment.get());
        }

        return ResponseEntity.notFound().build();
    }

    // Modifier une inscription
    @PutMapping("/{id}")
    public ResponseEntity<Enrollment> updateEnrollment(
            @PathVariable Long id,
            @RequestBody Enrollment enrollment) {

        Optional<Enrollment> existingEnrollment =
                enrollmentService.getEnrollmentById(id);

        if (!existingEnrollment.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Enrollment updatedEnrollment =
                enrollmentService.updateEnrollment(id, enrollment);

        return ResponseEntity.ok(updatedEnrollment);
    }

    // Supprimer une inscription
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnrollment(
            @PathVariable Long id) {

        Optional<Enrollment> existingEnrollment =
                enrollmentService.getEnrollmentById(id);

        if (!existingEnrollment.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        enrollmentService.deleteEnrollment(id);

        return ResponseEntity.noContent().build();
    }
}