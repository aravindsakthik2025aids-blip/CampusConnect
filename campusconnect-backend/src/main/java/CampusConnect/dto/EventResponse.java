
package CampusConnect.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import CampusConnect.entity.Event;

public record EventResponse(
        int eventId,
        String title,
        String description,
        String category,
        LocalDate eventDate,
        LocalTime eventTime,
        String venue,
        int capacity,
        int registrationCount,
        int organizerId,
        String organizerName) {

    public static EventResponse from(Event event, int registrationCount) {

        return new EventResponse(
                event.getEventId(),
                event.getTitle(),
                event.getDescription(),
                event.getCategory(),
                event.getEventDate(),
                event.getEventTime(),
                event.getVenue(),
                event.getCapacity(),
                registrationCount,
                event.getOrganizer().getUserId(),
                event.getOrganizer().getName()
        );
    }
}
