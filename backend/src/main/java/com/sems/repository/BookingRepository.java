package com.sems.repository;

import com.sems.entity.Booking;
import com.sems.entity.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByAttendeeIdOrderByCreatedAtDesc(Long attendeeId);
    List<Booking> findByEventOrganizerId(Long organizerId);
    List<Booking> findByEventIdAndStatus(Long eventId, BookingStatus status);
    boolean existsByEventIdAndAttendeeIdAndStatus(Long eventId, Long attendeeId, BookingStatus status);
}
