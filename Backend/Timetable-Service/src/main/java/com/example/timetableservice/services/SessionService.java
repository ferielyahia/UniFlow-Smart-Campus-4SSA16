package com.example.timetableservice.services;

import com.example.timetableservice.clients.CourseClient;
import com.example.timetableservice.clients.RoomClient;
import com.example.timetableservice.dto.RoomDto;
import com.example.timetableservice.entities.Session;
import com.example.timetableservice.entities.TimeSlot;
import com.example.timetableservice.entities.Timetable;
import com.example.timetableservice.repositories.SessionRepository;
import com.example.timetableservice.repositories.TimeSlotRepository;
import com.example.timetableservice.repositories.TimetableRepository;
import feign.FeignException;
import feign.RetryableException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;
    private final TimetableRepository timetableRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final CourseClient courseClient;
    private final RoomClient roomClient;

    public List<Session> findAll() {
        return sessionRepository.findAll();
    }

    public Session findById(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seance introuvable"));
    }

    public List<Session> findByTeacher(String teacherId) {
        return sessionRepository.findByTeacherId(teacherId);
    }

    public Session create(Session data) {
        return save(new Session(), data);
    }

    public Session update(Long id, Session data) {
        return save(findById(id), data);
    }

    public void delete(Long id) {
        sessionRepository.delete(findById(id));
    }

    private Session save(Session session, Session data) {
        Timetable timetable = findTimetable(data.getTimetable().getId());
        TimeSlot timeSlot = findTimeSlot(data.getTimeSlot().getId());

        // Communication synchrone (OpenFeign) : verifier cours et salle avant de planifier
        checkCourse(data.getCourseId());
        checkRoom(data.getRoomId());

        // Pas deux seances sur le meme creneau pour la salle, l'enseignant ou le groupe
        boolean conflict = sessionRepository.findByTimeSlotId(timeSlot.getId()).stream()
                .filter(other -> !Objects.equals(other.getId(), session.getId()))
                .anyMatch(other -> other.getRoomId().equals(data.getRoomId())
                        || other.getTeacherId().equals(data.getTeacherId())
                        || other.getTimetable().getGroupName().equals(timetable.getGroupName()));
        if (conflict) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Salle, enseignant ou groupe deja occupe");
        }

        session.setCourseId(data.getCourseId());
        session.setRoomId(data.getRoomId());
        session.setTeacherId(data.getTeacherId());
        session.setSessionType(data.getSessionType());
        session.setTimetable(timetable);
        session.setTimeSlot(timeSlot);
        return sessionRepository.save(session);
    }

    private void checkCourse(Object courseId) {
        Long id = toLong(courseId, "courseId");
        try {
            courseClient.findById(id);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cours introuvable (id=" + id + ")");
        } catch (RuntimeException e) {
            throw remoteError("Course-Service", e);
        }
    }

    private void checkRoom(Object roomId) {
        Long id = toLong(roomId, "roomId");
        RoomDto room;
        try {
            room = roomClient.findById(id);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salle introuvable (id=" + id + ")");
        } catch (RuntimeException e) {
            throw remoteError("Room-Service", e);
        }
        if (room == null || !"AVAILABLE".equalsIgnoreCase(room.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Salle non disponible (statut: "
                    + (room == null ? "inconnu" : room.status()) + ")");
        }
    }

    private ResponseStatusException remoteError(String service, RuntimeException e) {
        if (e instanceof RetryableException || (e instanceof FeignException fe && fe.status() == 503)) {
            return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, service + " est indisponible");
        }
        if (e instanceof FeignException) {
            return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, service + " a renvoye une erreur");
        }
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Reponse invalide de " + service);
    }

    private Long toLong(Object value, String field) {
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " est obligatoire");
        }
        try {
            return Long.valueOf(value.toString());
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " doit etre numerique");
        }
    }

    private Timetable findTimetable(Long id) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "timetable.id est obligatoire");
        }
        return timetableRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Emploi du temps introuvable"));
    }

    private TimeSlot findTimeSlot(Long id) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "timeSlot.id est obligatoire");
        }
        return timeSlotRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Creneau introuvable"));
    }
}
