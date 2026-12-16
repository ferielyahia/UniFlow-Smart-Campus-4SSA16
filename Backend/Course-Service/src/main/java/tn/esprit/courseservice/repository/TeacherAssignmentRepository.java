package tn.esprit.courseservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.courseservice.entity.TeacherAssignment;

import java.util.List;

public interface TeacherAssignmentRepository extends JpaRepository<TeacherAssignment, Long> {
    List<TeacherAssignment> findByTeacherId(Long teacherId);
}