package com.sems.controller;

import com.sems.dto.BookingDTOs.CheckInRequest;
import com.sems.dto.BookingDTOs.CheckInResponse;
import com.sems.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkin")
public class CheckInController {

    private final BookingService bookingService;

    public CheckInController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/verify")
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public ResponseEntity<CheckInResponse> verify(@Valid @RequestBody CheckInRequest request) {
        return ResponseEntity.ok(bookingService.verifyAndCheckIn(request.qrToken()));
    }
}
