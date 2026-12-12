package com.sems.repository;

import com.sems.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByEventIdOrderByCreatedAtDesc(Long eventId);
    Optional<Feedback> findByEventIdAndAttendeeId(Long eventId, Long attendeeId);
}
