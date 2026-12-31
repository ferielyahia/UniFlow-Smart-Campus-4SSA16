package tn.esprit.courseservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.courseservice.entity.Course;
import tn.esprit.courseservice.entity.Subject;
import tn.esprit.courseservice.producer.CourseProducer;
import tn.esprit.courseservice.repository.CourseRepository;
import tn.esprit.courseservice.repository.SubjectRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
@Tag(name = "Courses", description = "Gestion des cours")
public class CourseController {

    private static final Logger log = LoggerFactory.getLogger(CourseController.class);

    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;
    private final CourseProducer courseProducer;

    @Value("${server.port}")
    private String port;

    public CourseController(CourseRepository courseRepository,
                            SubjectRepository subjectRepository,
                            CourseProducer courseProducer) {
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
        this.courseProducer = courseProducer;
    }

    @Operation(summary = "Lister tous les cours")
    @ApiResponse(responseCode = "200", description = "Liste des cours")
    @GetMapping
    public List<Course> getAll() {
        return courseRepository.findAll();
    }

    @Operation(summary = "Récupérer un cours par ID")
    @ApiResponse(responseCode = "200", description = "Cours trouvé")
    @ApiResponse(responseCode = "404", description = "Cours introuvable")
    @GetMapping("/{id}")
    public ResponseEntity<Course> getById(@PathVariable Long id) {
        return courseRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Indiquer quelle instance du service répond (test du load balancing)")
    @ApiResponse(responseCode = "200", description = "Port de l'instance")
    @GetMapping("/instance")
    public Map<String, String> instance() {
        log.info("Requete /instance traitee par l'instance du port {}", port);
        return Map.of("service", "course-service", "port", port);
    }

    @Operation(summary = "Créer un cours")
    @ApiResponse(responseCode = "201", description = "Cours créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    public ResponseEntity<Course> create(@RequestBody Course course) {
        if (course.getTitle() == null || course.getSubject() == null || course.getSubject().getId() == null) {
            return ResponseEntity.badRequest().build();
        }
        Subject subject = subjectRepository.findById(course.getSubject().getId()).orElse(null);
        if (subject == null) {
            return ResponseEntity.badRequest().build();
        }
        course.setId(null);
        course.setSubject(subject);
        Course saved = courseRepository.save(course);
        courseProducer.envoyerNotification("Nouveau cours disponible : " + saved.getTitle());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @Operation(summary = "Modifier un cours")
    @ApiResponse(responseCode = "200", description = "Cours modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Cours introuvable")
    @PutMapping("/{id}")
    public ResponseEntity<Course> update(@PathVariable Long id, @RequestBody Course data) {
        Course existing = courseRepository.findById(id).orElse(null);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        if (data.getTitle() == null) {
            return ResponseEntity.badRequest().build();
        }
        existing.setTitle(data.getTitle());
        existing.setDescription(data.getDescription());
        existing.setCredits(data.getCredits());
        if (data.getSubject() != null && data.getSubject().getId() != null) {
            Subject subject = subjectRepository.findById(data.getSubject().getId()).orElse(null);
            if (subject == null) {
                return ResponseEntity.badRequest().build();
            }
            existing.setSubject(subject);
        }
        return ResponseEntity.ok(courseRepository.save(existing));
    }

    @Operation(summary = "Ouvrir ou fermer un cours aux inscriptions")
    @ApiResponse(responseCode = "200", description = "Disponibilité modifiée")
    @ApiResponse(responseCode = "404", description = "Cours introuvable")
    @PatchMapping("/{id}/availability")
    public ResponseEntity<Course> setAvailability(@PathVariable Long id,
                                                  @RequestParam boolean available) {
        Course course = courseRepository.findById(id).orElse(null);
        if (course == null) {
            return ResponseEntity.notFound().build();
        }
        course.setAvailable(available);
        Course saved = courseRepository.save(course);
        if (!available) {
            courseProducer.envoyerCoursFerme("Cours fermé : " + saved.getTitle()
                    + " (id=" + saved.getId() + ")");
        }
        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "Supprimer un cours")
    @ApiResponse(responseCode = "204", description = "Cours supprimé")
    @ApiResponse(responseCode = "404", description = "Cours introuvable")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!courseRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        courseRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}