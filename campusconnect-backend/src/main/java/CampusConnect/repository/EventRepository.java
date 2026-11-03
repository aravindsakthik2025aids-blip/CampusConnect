package CampusConnect.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;

import CampusConnect.entity.Event;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Integer> {
    List<Event> findAllByOrderByEventDateAscEventTimeAsc();

    List<Event> findByOrganizer_UserIdOrderByEventDateAscEventTimeAsc(int userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select event from Event event where event.eventId = :eventId")
    Optional<Event> findByIdForUpdate(@Param("eventId") int eventId);
}