package com.uniflow.campuslife.Services.Impls;

import com.uniflow.campuslife.Client.StudentClient;
import com.uniflow.campuslife.Domain.Event;
import com.uniflow.campuslife.Domain.Registration;
import com.uniflow.campuslife.Repository.IEventRepository;
import com.uniflow.campuslife.Repository.IRegistrationRepository;
import com.uniflow.campuslife.Services.IRegistrationServices;
import feign.FeignException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RegistrationServices implements IRegistrationServices {

    private final IRegistrationRepository iRegistrationRepo;
    private final IEventRepository iEventRepo;
    private final StudentClient studentClient;

    @Override
    public Registration addRegistration(Registration registration, Long idEvent) {

        // 1. Vérifier l'existence de l'événement
        Event event = iEventRepo.findById(idEvent)
                .orElseThrow(() -> new EntityNotFoundException("Event not found"));

        // 2. Vérifier l'existence de l'étudiant via OpenFeign
        try {
    studentClient.getStudentById(registration.getStudentId());

} catch (FeignException.NotFound e) {
    throw new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Student not found"
    );

} catch (FeignException e) {
    throw new ResponseStatusException(
            HttpStatus.SERVICE_UNAVAILABLE,
            "Student-Service is currently unavailable"
    );
}

        // 3. Associer l'événement et sauvegarder
        registration.setEvent(event);
        return iRegistrationRepo.save(registration);
    }

    @Override
    public Registration getRegistration(Long id) {
        return iRegistrationRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Registration not found"));
    }

    @Override
    public Registration updateRegistration(Long id, Registration registration) {
        registration.setId(id);
        registration.setEvent(getRegistration(id).getEvent());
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
