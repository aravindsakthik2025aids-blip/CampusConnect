package CampusConnect.dto;

import java.time.LocalDateTime;

import CampusConnect.entity.Registration;

public record RegistrationResponse(
        int registrationId,
        int eventId,
        String eventTitle,
        String eventCategory,
        java.time.LocalDate eventDate,
        java.time.LocalTime eventTime,
        String venue,
        LocalDateTime registrationDate,
        Registration.Status status) {

    public static RegistrationResponse from(Registration registration) {
        return new RegistrationResponse(
                registration.getRegistrationId(),
                registration.getEvent().getEventId(),
                registration.getEvent().getTitle(),
                registration.getEvent().getCategory(),
                registration.getEvent().getEventDate(),
                registration.getEvent().getEventTime(),
                registration.getEvent().getVenue(),
                registration.getRegistrationDate(),
                registration.getStatus());
    }
}
