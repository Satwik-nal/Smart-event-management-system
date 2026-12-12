package com.sems.controller;

import com.sems.dto.BookingDTOs.OrganizerAnalyticsResponse;
import com.sems.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/organizer")
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public ResponseEntity<OrganizerAnalyticsResponse> getOrganizerAnalytics(Authentication auth) {
        return ResponseEntity.ok(analyticsService.getOrganizerSummary(auth.getName()));
    }
}
