package com.sems.repository;

import com.sems.entity.WaitlistEntry;
import com.sems.entity.enums.WaitlistStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WaitlistRepository extends JpaRepository<WaitlistEntry, Long> {
    List<WaitlistEntry> findByTicketTierIdAndStatusOrderByCreatedAtAsc(Long tierId, WaitlistStatus status);
    List<WaitlistEntry> findByAttendeeIdOrderByCreatedAtDesc(Long attendeeId);
}
