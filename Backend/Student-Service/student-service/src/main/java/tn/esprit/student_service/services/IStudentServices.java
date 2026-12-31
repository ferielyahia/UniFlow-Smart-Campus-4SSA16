package tn.esprit.student_service.services;

import tn.esprit.student_service.entities.Student;

import java.util.List;
import java.util.Optional;

public interface IStudentServices {

    Student addStudent(Student student);

    List<Student> getAllStudents();

    Optional<Student> getStudentById(Long id);

    Student updateStudent(Long id, Student student);

    void deleteStudent(Long id);
}