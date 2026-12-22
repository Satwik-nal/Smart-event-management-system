package com.sems.repository;

import com.sems.entity.Booking;
import com.sems.entity.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByAttendeeIdOrderByCreatedAtDesc(Long attendeeId);
    List<Booking> findByEventOrganizerId(Long organizerId);
    List<Booking> findByEventIdAndStatus(Long eventId, BookingStatus status);
    boolean existsByEventIdAndAttendeeIdAndStatus(Long eventId, Long attendeeId, BookingStatus status);

    @Query("SELECT b.ticketTier.id FROM Booking b WHERE b.id = :id")
    Optional<Long> findTierIdById(@Param("id") Long id);
}
