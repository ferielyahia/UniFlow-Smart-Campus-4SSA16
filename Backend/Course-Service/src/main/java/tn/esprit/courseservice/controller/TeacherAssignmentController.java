package tn.esprit.courseservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.courseservice.entity.Course;
import tn.esprit.courseservice.entity.TeacherAssignment;
import tn.esprit.courseservice.producer.CourseProducer;
import tn.esprit.courseservice.repository.CourseRepository;
import tn.esprit.courseservice.repository.TeacherAssignmentRepository;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@Tag(name = "Assignments", description = "Gestion des affectations d'enseignants")
public class TeacherAssignmentController {

    private final TeacherAssignmentRepository assignmentRepository;
    private final CourseRepository courseRepository;
    private final CourseProducer courseProducer;

    public TeacherAssignmentController(TeacherAssignmentRepository assignmentRepository,
                                       CourseRepository courseRepository,
                                       CourseProducer courseProducer) {
        this.assignmentRepository = assignmentRepository;
        this.courseRepository = courseRepository;
        this.courseProducer = courseProducer;
    }

    @Operation(summary = "Lister toutes les affectations")
    @ApiResponse(responseCode = "200", description = "Liste des affectations")
    @GetMapping
    public List<TeacherAssignment> getAll() {
        return assignmentRepository.findAll();
    }

    @Operation(summary = "Récupérer une affectation par ID")
    @ApiResponse(responseCode = "200", description = "Affectation trouvée")
    @ApiResponse(responseCode = "404", description = "Affectation introuvable")
    @GetMapping("/{id}")
    public ResponseEntity<TeacherAssignment> getById(@PathVariable Long id) {
        return assignmentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Lister les affectations d'un enseignant")
    @ApiResponse(responseCode = "200", description = "Liste des affectations (vide si aucune)")
    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<List<TeacherAssignment>> getByTeacher(@PathVariable Long teacherId) {
        return ResponseEntity.ok(assignmentRepository.findByTeacherId(teacherId));
    }

    @Operation(summary = "Créer une affectation")
    @ApiResponse(responseCode = "201", description = "Affectation créée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    public ResponseEntity<TeacherAssignment> create(@RequestBody TeacherAssignment assignment) {
        if (assignment.getTeacherId() == null || assignment.getCourse() == null
                || assignment.getCourse().getId() == null) {
            return ResponseEntity.badRequest().build();
        }
        Course course = courseRepository.findById(assignment.getCourse().getId()).orElse(null);
        if (course == null) {
            return ResponseEntity.badRequest().build();
        }
        assignment.setId(null);
        assignment.setCourse(course);
        TeacherAssignment saved = assignmentRepository.save(assignment);
        courseProducer.envoyerAffectation("Enseignant " + saved.getTeacherId()
                + " affecté au cours " + course.getTitle() + " (" + saved.getRole() + ")");
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @Operation(summary = "Modifier une affectation")
    @ApiResponse(responseCode = "200", description = "Affectation modifiée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Affectation introuvable")
    @PutMapping("/{id}")
    public ResponseEntity<TeacherAssignment> update(@PathVariable Long id,
                                                    @RequestBody TeacherAssignment data) {
        TeacherAssignment existing = assignmentRepository.findById(id).orElse(null);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        if (data.getTeacherId() == null) {
            return ResponseEntity.badRequest().build();
        }
        existing.setTeacherId(data.getTeacherId());
        existing.setRole(data.getRole());
        return ResponseEntity.ok(assignmentRepository.save(existing));
    }

    @Operation(summary = "Supprimer une affectation")
    @ApiResponse(responseCode = "204", description = "Affectation supprimée")
    @ApiResponse(responseCode = "404", description = "Affectation introuvable")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!assignmentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        assignmentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}