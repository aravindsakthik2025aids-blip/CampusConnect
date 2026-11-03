package CampusConnect.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import CampusConnect.dto.RegistrationRequest;
import CampusConnect.dto.RegistrationResponse;
import CampusConnect.entity.Event;
import CampusConnect.entity.Registration;
import CampusConnect.entity.User;
import CampusConnect.repository.EventRepository;
import CampusConnect.repository.RegistrationRepository;
import CampusConnect.repository.UserRepository;

@Service
public class RegistrationService {
    private final RegistrationRepository registrationRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    public RegistrationService(
            RegistrationRepository registrationRepository,
            UserRepository userRepository,
            EventRepository eventRepository) {
        this.registrationRepository = registrationRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    public RegistrationResponse register(RegistrationRequest request, int studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (student.getRole() != User.Role.STUDENT) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only students can register for events");
        }

        Event event = eventRepository.findByIdForUpdate(request.getEventId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        if (registrationRepository.existsByStudent_UserIdAndEvent_EventIdAndStatus(
                studentId, event.getEventId(), Registration.Status.REGISTERED)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You are already registered for this event");
        }
        if (registrationRepository.countByEvent_EventIdAndStatus(
                event.getEventId(), Registration.Status.REGISTERED) >= event.getCapacity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This event has reached capacity");
        }

        Registration registration = new Registration();
        registration.setStudent(student);
        registration.setEvent(event);
        registration.setRegistrationDate(LocalDateTime.now());
        registration.setStatus(Registration.Status.REGISTERED);
        return RegistrationResponse.from(registrationRepository.save(registration));
    }

    @Transactional(readOnly = true)
    public List<RegistrationResponse> getForStudent(int studentId) {
        return registrationRepository.findAllByStudent_UserIdOrderByRegistrationDateDesc(studentId).stream()
                .map(RegistrationResponse::from)
                .toList();
    }

    @Transactional
    public void cancel(int registrationId, int studentId) {
        Registration registration = registrationRepository
                .findByRegistrationIdAndStudent_UserId(registrationId, studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registration not found"));
        if (registration.getStatus() == Registration.Status.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Registration is already cancelled");
        }
        registration.setStatus(Registration.Status.CANCELLED);
    }
}
