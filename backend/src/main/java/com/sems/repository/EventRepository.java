package com.sems.repository;

import com.sems.entity.Event;
import com.sems.entity.enums.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByStatusOrderByStartTimeAsc(EventStatus status);
    List<Event> findByOrganizerIdOrderByStartTimeDesc(Long organizerId);

    @Query("""
        SELECT e FROM Event e
        WHERE e.deliveryMode = 'IN_PERSON'
          AND e.venue.id = :venueId
          AND LOWER(e.hallName) = LOWER(:hallName)
          AND e.status <> com.sems.entity.enums.EventStatus.CANCELLED
          AND e.startTime < :endTime
          AND e.endTime > :startTime
    """)
    List<Event> findClashingEvents(
            @Param("venueId") Long venueId,
            @Param("hallName") String hallName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query("""
        SELECT e FROM Event e
        WHERE e.status = com.sems.entity.enums.EventStatus.PUBLISHED
          AND e.reminderSent = false
          AND e.startTime BETWEEN :fromTime AND :toTime
    """)
    List<Event> findEventsNeedingReminder(
            @Param("fromTime") LocalDateTime fromTime,
            @Param("toTime") LocalDateTime toTime
    );
}
