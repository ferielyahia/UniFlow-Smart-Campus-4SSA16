package tn.esprit.student_service.controllers;

import tn.esprit.student_service.entities.AcademicYear;
import tn.esprit.student_service.services.impls.AcademicYearService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/academic-years")
public class AcademicYearController {

    private final AcademicYearService academicYearService;

    public AcademicYearController(AcademicYearService academicYearService) {
        this.academicYearService = academicYearService;
    }

    // Ajouter une année académique
    @PostMapping
    public ResponseEntity<AcademicYear> addAcademicYear(
            @RequestBody AcademicYear academicYear) {

        AcademicYear savedAcademicYear =
                academicYearService.addAcademicYear(academicYear);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedAcademicYear);
    }

    // Récupérer toutes les années académiques
    @GetMapping
    public List<AcademicYear> getAllAcademicYears() {
        return academicYearService.getAllAcademicYears();
    }

    // Récupérer une année académique par ID
    @GetMapping("/{id}")
    public ResponseEntity<AcademicYear> getAcademicYearById(
            @PathVariable Long id) {

        Optional<AcademicYear> academicYear =
                academicYearService.getAcademicYearById(id);

        if (academicYear.isPresent()) {
            return ResponseEntity.ok(academicYear.get());
        }

        return ResponseEntity.notFound().build();
    }

    // Modifier une année académique
    @PutMapping("/{id}")
    public ResponseEntity<AcademicYear> updateAcademicYear(
            @PathVariable Long id,
            @RequestBody AcademicYear academicYear) {

        Optional<AcademicYear> existingAcademicYear =
                academicYearService.getAcademicYearById(id);

        if (!existingAcademicYear.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        AcademicYear updatedAcademicYear =
                academicYearService.updateAcademicYear(id, academicYear);

        return ResponseEntity.ok(updatedAcademicYear);
    }

    // Supprimer une année académique
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicYear(
            @PathVariable Long id) {

        Optional<AcademicYear> existingAcademicYear =
                academicYearService.getAcademicYearById(id);

        if (!existingAcademicYear.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        academicYearService.deleteAcademicYear(id);

        return ResponseEntity.noContent().build();
    }
}