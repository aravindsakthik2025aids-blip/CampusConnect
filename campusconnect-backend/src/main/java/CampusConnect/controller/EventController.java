package CampusConnect.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

import CampusConnect.config.ApiAuthenticationInterceptor;
import CampusConnect.dto.EventRequest;
import CampusConnect.dto.EventResponse;
import CampusConnect.service.EventService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/events")
@Validated
public class EventController {
    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<EventResponse> getAllEvents() {
        return eventService.getAllEvents();
    }

    @GetMapping("/{id}")
    public EventResponse getEventById(@PathVariable int id) {
        return eventService.getEventById(id);
    }

    @GetMapping("/organizer/mine")
    public List<EventResponse> getOrganizerEvents(HttpServletRequest request) {
        return eventService.getOrganizerEvents(authenticatedUserId(request));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse createEvent(
            @Valid @RequestBody EventRequest event,
            HttpServletRequest request) {
        return eventService.createEvent(event, authenticatedUserId(request));
    }

    @PutMapping("/{id}")
    public EventResponse updateEvent(
            @PathVariable int id,
            @Valid @RequestBody EventRequest event,
            HttpServletRequest request) {
        return eventService.updateEvent(id, event, authenticatedUserId(request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEvent(@PathVariable int id, HttpServletRequest request) {
        eventService.deleteEvent(id, authenticatedUserId(request));
    }

    private int authenticatedUserId(HttpServletRequest request) {
        return (int) request.getAttribute(ApiAuthenticationInterceptor.USER_ID_ATTRIBUTE);
    }
}
