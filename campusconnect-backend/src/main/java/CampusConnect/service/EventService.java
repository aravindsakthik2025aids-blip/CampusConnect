
package CampusConnect.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import CampusConnect.dto.EventRequest;
import CampusConnect.dto.EventResponse;
import CampusConnect.entity.Event;
import CampusConnect.entity.Registration;
import CampusConnect.entity.User;
import CampusConnect.repository.EventRepository;
import CampusConnect.repository.RegistrationRepository;
import CampusConnect.repository.UserRepository;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final RegistrationRepository registrationRepository;

    public EventService(
            EventRepository eventRepository,
            UserRepository userRepository,
            RegistrationRepository registrationRepository) {

        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.registrationRepository = registrationRepository;
    }

    @Transactional
    public EventResponse createEvent(EventRequest request, int organizerId) {

        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Organizer not found"));

        if (organizer.getRole() != User.Role.ORGANIZER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only organizers can create events");
        }

        Event event = new Event();
        event.setTitle(request.getTitle().trim());
        event.setDescription(request.getDescription().trim());
        event.setCategory(request.getCategory().trim());
        event.setEventDate(request.getEventDate());
        event.setEventTime(request.getEventTime());
        event.setVenue(request.getVenue().trim());
        event.setCapacity(request.getCapacity());
        event.setOrganizer(organizer);

        return EventResponse.from(eventRepository.save(event), 0);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getAllEvents() {
        return toResponses(
                eventRepository.findAllByOrderByEventDateAscEventTimeAsc());
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getOrganizerEvents(int organizerId) {

        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Organizer not found"));

        if (organizer.getRole() != User.Role.ORGANIZER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only organizers can view organizer events");
        }

        return toResponses(
                eventRepository.findByOrganizer_UserIdOrderByEventDateAscEventTimeAsc(
                        organizerId));
    }

    @Transactional(readOnly = true)
    public EventResponse getEventById(int id) {

        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));

        return toResponse(event);
    }

    @Transactional
    public EventResponse updateEvent(
            int eventId, EventRequest request, int organizerId) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));

        if (event.getOrganizer().getUserId() != organizerId) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only update your own events");
        }

        long registrations =
                registrationRepository.countByEvent_EventIdAndStatus(
                        eventId, Registration.Status.REGISTERED);

        if (request.getCapacity() < registrations) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Capacity cannot be lower than current registrations");
        }

        event.setTitle(request.getTitle().trim());
        event.setDescription(request.getDescription().trim());
        event.setCategory(request.getCategory().trim());
        event.setEventDate(request.getEventDate());
        event.setEventTime(request.getEventTime());
        event.setVenue(request.getVenue().trim());
        event.setCapacity(request.getCapacity());

        return toResponse(eventRepository.save(event));
    }

    @Transactional
    public void deleteEvent(int eventId, int organizerId) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));

        if (event.getOrganizer().getUserId() != organizerId) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only delete your own events");
        }

        if (registrationRepository.countByEvent_EventId(eventId) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Events with registrations cannot be deleted");
        }

        eventRepository.delete(event);
    }

    private EventResponse toResponse(Event event) {

        int registrations = Math.toIntExact(
                registrationRepository.countByEvent_EventIdAndStatus(
                        event.getEventId(),
                        Registration.Status.REGISTERED));

        return EventResponse.from(event, registrations);
    }

    @SuppressWarnings("null")
    private List<EventResponse> toResponses(List<Event> events) {

        if (events.isEmpty()) {
            return List.of();
        }

        List<Integer> eventIds = events.stream()
                .map(Event::getEventId)
                .toList();

        Map<Integer, Integer> registrationsByEvent =
                registrationRepository.countRegistrationsForEvents(
                        eventIds,
                        Registration.Status.REGISTERED)
                        .stream()
                        .collect(Collectors.toMap(
                                RegistrationRepository.EventRegistrationCount::getEventId,
                                count -> Math.toIntExact(
                                        count.getRegistrationCount())));

        return events.stream()
                .map(event -> EventResponse.from(
                        event,
                        registrationsByEvent.getOrDefault(
                                event.getEventId(), 0)))
                .toList();
    }
}
