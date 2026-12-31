
package tn.esprit.student_service.services.impls;

import tn.esprit.student_service.entities.Student;
import org.springframework.stereotype.Service;
import tn.esprit.student_service.repositories.StudentRepository;
import tn.esprit.student_service.services.IStudentServices;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService implements IStudentServices {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Ajouter un étudiant
    public Student addStudent(Student student) {
        return studentRepository.save(student);
    }

    // Récupérer tous les étudiants
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // Récupérer un étudiant par ID
    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    // Modifier un étudiant
    public Student updateStudent(Long id, Student student) {
    Student existingStudent = studentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Étudiant introuvable"));

    if (student.getFirstName() != null)
        existingStudent.setFirstName(student.getFirstName());

    if (student.getLastName() != null)
        existingStudent.setLastName(student.getLastName());

    if (student.getEmail() != null)
        existingStudent.setEmail(student.getEmail());

    if (student.getPhone() != null)
        existingStudent.setPhone(student.getPhone());

    if (student.getDateOfBirth() != null)
        existingStudent.setDateOfBirth(student.getDateOfBirth());

    if (student.getRegistrationNumber() != null)
        existingStudent.setRegistrationNumber(student.getRegistrationNumber());

    if (student.getStatus() != null)
        existingStudent.setStatus(student.getStatus());

    return studentRepository.save(existingStudent);
}

    // Supprimer un étudiant
    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }
}
