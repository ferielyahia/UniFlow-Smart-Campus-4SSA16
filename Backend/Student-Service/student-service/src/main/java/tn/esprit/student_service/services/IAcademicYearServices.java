package tn.esprit.student_service.services;

import tn.esprit.student_service.entities.AcademicYear;

import java.util.List;
import java.util.Optional;

public interface IAcademicYearServices {

    AcademicYear addAcademicYear(AcademicYear academicYear);

    List<AcademicYear> getAllAcademicYears();

    Optional<AcademicYear> getAcademicYearById(Long id);

    AcademicYear updateAcademicYear(Long id, AcademicYear academicYear);

    void deleteAcademicYear(Long id);
}