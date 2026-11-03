package CampusConnect.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import CampusConnect.entity.Registration;
import CampusConnect.entity.Registration.Status;

public interface RegistrationRepository extends JpaRepository<Registration, Integer> {
    boolean existsByStudent_UserIdAndEvent_EventIdAndStatus(
            int studentId, int eventId, Status status);

    long countByEvent_EventIdAndStatus(int eventId, Status status);

    long countByEvent_EventId(int eventId);

    @Query("""
            select registration.event.eventId as eventId,
                   count(registration) as registrationCount
            from Registration registration
            where registration.status = :status
              and registration.event.eventId in :eventIds
            group by registration.event.eventId
            """)
    List<EventRegistrationCount> countRegistrationsForEvents(
            @Param("eventIds") List<Integer> eventIds,
            @Param("status") Status status);

    List<Registration> findAllByStudent_UserIdOrderByRegistrationDateDesc(int studentId);

    Optional<Registration> findByRegistrationIdAndStudent_UserId(int registrationId, int studentId);

    interface EventRegistrationCount {
        Integer getEventId();

        Long getRegistrationCount();
    }
}