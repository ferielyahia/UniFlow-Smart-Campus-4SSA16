package com.uniflow.campuslife.Repository;

import com.uniflow.campuslife.Domain.Registration;
import com.uniflow.campuslife.Domain.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRegistrationRepository extends JpaRepository<Registration,Long> {
    // l'étudiant est-il déjà inscrit à cet événement ?
    boolean existsByEventIdAndStudentId(Long eventId, Long studentId);

    // nombre d'inscriptions confirmées (pour la capacité)
    long countByEventIdAndStatus(Long eventId, RegistrationStatus status);
}
