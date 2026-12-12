package com.sems.controller;

import com.sems.dto.BookingDTOs.*;
import com.sems.entity.Organizer;
import com.sems.entity.Venue;
import com.sems.repository.*;
import com.sems.service.AnalyticsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final BookingRepository bookingRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final AnalyticsService analyticsService;

    public AdminController(
            UserRepository userRepository,
            EventRepository eventRepository,
            VenueRepository venueRepository,
            BookingRepository bookingRepository,
            NotificationLogRepository notificationLogRepository,
            AnalyticsService analyticsService) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.bookingRepository = bookingRepository;
        this.notificationLogRepository = notificationLogRepository;
        this.analyticsService = analyticsService;
    }

    @GetMapping("/overview")
    public ResponseEntity<AdminOverviewResponse> getOverview() {
        OrganizerAnalyticsResponse summary = analyticsService.getPlatformSummary();
        return ResponseEntity.ok(new AdminOverviewResponse(
                userRepository.count(),
                eventRepository.count(),
                venueRepository.count(),
                bookingRepository.count(),
                summary.totalAttendance(),
                summary.totalRevenue(),
                summary.eventBreakdown()
        ));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserSummary>> listUsers() {
        return ResponseEntity.ok(userRepository.findAll().stream()
                .map(u -> new UserSummary(
                        u.getId(),
                        u.getFullName(),
                        u.getEmail(),
                        u.getPhone(),
                        u.getRole(),
                        u instanceof Organizer o ? o.getOrganizationName() : null
                ))
                .toList());
    }

    @PostMapping("/venues")
    public ResponseEntity<Venue> createVenue(@Valid @RequestBody CreateVenueRequest req) {
        Venue saved = venueRepository.save(new Venue(req.name(), req.address(), req.city(), req.maxCapacity()));
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationLogResponse>> listNotifications() {
        return ResponseEntity.ok(notificationLogRepository.findTop50ByOrderBySentAtDesc().stream()
                .map(n -> new NotificationLogResponse(
                        n.getId(), n.getChannel(), n.getRecipient(), n.getSubject(), n.getMessage(), n.getSentAt()))
                .toList());
    }
}
