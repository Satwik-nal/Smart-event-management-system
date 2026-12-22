package com.sems.controller;

import com.sems.dto.EventDTOs.CreateEventRequest;
import com.sems.dto.EventDTOs.EventResponse;
import com.sems.entity.Venue;
import com.sems.repository.VenueRepository;
import com.sems.service.ConcurrencyLockManager;
import com.sems.service.EventReminderScheduler;
import com.sems.service.EventService;
import com.sems.service.RecommendationService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class EventController {

    private final EventService eventService;
    private final RecommendationService recommendationService;
    private final VenueRepository venueRepository;
    private final EventReminderScheduler reminderScheduler;
    private final ConcurrencyLockManager lockManager;

    public EventController(
            EventService eventService,
            RecommendationService recommendationService,
            VenueRepository venueRepository,
            EventReminderScheduler reminderScheduler,
            ConcurrencyLockManager lockManager) {
        this.eventService = eventService;
        this.recommendationService = recommendationService;
        this.venueRepository = venueRepository;
        this.reminderScheduler = reminderScheduler;
        this.lockManager = lockManager;
    }

    @GetMapping("/events")
    public ResponseEntity<List<EventResponse>> listEvents(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long venueId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(eventService.getPublishedEvents(category, venueId, date, q));
    }

    @GetMapping("/events/{id}")
    public ResponseEntity<EventResponse> getEvent(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getEventById(id));
    }

    @GetMapping("/events/recommendations")
    public ResponseEntity<List<EventResponse>> getRecommendations(Authentication auth) {
        return ResponseEntity.ok(recommendationService.recommendForUser(auth.getName()));
    }

    @GetMapping("/events/organizer")
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public ResponseEntity<List<EventResponse>> getOrganizerEvents(Authentication auth) {
        return ResponseEntity.ok(eventService.getOrganizerEvents(auth.getName()));
    }

    @PostMapping("/events")
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public ResponseEntity<EventResponse> createEvent(
            @Valid @RequestBody CreateEventRequest request,
            Authentication auth) {
        Long venueLockKey = "IN_PERSON".equalsIgnoreCase(request.deliveryMode())
                ? (request.venueId() != null ? request.venueId() : 1L)
                : null;
        EventResponse created = lockManager.runWithVenueLock(
                venueLockKey,
                () -> eventService.createEvent(request, auth.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/events/{id}/reminders")
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public ResponseEntity<Map<String, Object>> sendReminders(@PathVariable Long id) {
        int count = reminderScheduler.triggerManualReminders(id);
        return ResponseEntity.ok(Map.of(
                "message", "Sent Email & SMS reminders to " + count + " confirmed registration(s).",
                "notifiedRegistrations", count
        ));
    }

    @GetMapping("/venues")
    public ResponseEntity<List<Venue>> listVenues() {
        return ResponseEntity.ok(venueRepository.findAll());
    }
}
