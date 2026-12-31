package com.uniflow.campuslife.Services.Impls;

import com.uniflow.campuslife.Domain.Event;
import com.uniflow.campuslife.Domain.EventStatus;
import com.uniflow.campuslife.Domain.Registration;
import com.uniflow.campuslife.Domain.RegistrationStatus;
import com.uniflow.campuslife.FeignClient.StudentClient;
import com.uniflow.campuslife.Repository.IEventRepository;
import com.uniflow.campuslife.Repository.IRegistrationRepository;
import com.uniflow.campuslife.Services.IRegistrationServices;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RegistrationServices implements IRegistrationServices {
    private final IRegistrationRepository iRegistrationRepo;
    private final IEventRepository iEventRepo;
    private final StudentClient studentClient; // appel synchrone OpenFeign

    @Override
    public Registration addRegistration(Registration registration, Long idEvent) {
        // Règle 1 : l'événement doit exister
        Event event = iEventRepo.findById(idEvent)
                .orElseThrow(() -> new EntityNotFoundException("Événement introuvable"));

        // Règle 2 : l'étudiant doit exister (appel synchrone vers Student)
        // si Student renvoie 404 → FeignException.NotFound → 404
        studentClient.findById(registration.getStudentId());

        // Règle 3 : l'événement doit être publié
        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Événement non publié");
        }
        // Règle 4 : une seule inscription par étudiant et par événement
        if (iRegistrationRepo.existsByEventIdAndStudentId(idEvent, registration.getStudentId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Étudiant déjà inscrit à cet événement");
        }
        // Règle 5 : capacité
        if (event.getCapacity() != null && iRegistrationRepo
                .countByEventIdAndStatus(idEvent, RegistrationStatus.CONFIRMED) >= event.getCapacity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Événement complet");
        }

        registration.setEvent(event);
        registration.setRegistrationDate(LocalDate.now());
        registration.setStatus(RegistrationStatus.CONFIRMED);
        return iRegistrationRepo.save(registration);
    }

    @Override
    public Registration getRegistration(Long id) {
        return iRegistrationRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inscription introuvable"));
    }

    @Override
    public Registration updateRegistration(Long id, Registration registration) {
        Registration existing = getRegistration(id);
        registration.setId(id);
        registration.setEvent(existing.getEvent());
        return iRegistrationRepo.save(registration);
    }

    @Override
    public void deleteRegistration(Long id) {
        iRegistrationRepo.deleteById(id);
    }

    @Override
    public List<Registration> getAll() {
        return iRegistrationRepo.findAll();
    }
}