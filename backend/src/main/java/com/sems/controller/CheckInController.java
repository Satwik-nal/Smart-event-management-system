package com.sems.controller;

import com.sems.dto.BookingDTOs.CheckInRequest;
import com.sems.dto.BookingDTOs.CheckInResponse;
import com.sems.service.BookingService;
import com.sems.service.ConcurrencyLockManager;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkin")
public class CheckInController {

    private final BookingService bookingService;
    private final ConcurrencyLockManager lockManager;

    public CheckInController(BookingService bookingService, ConcurrencyLockManager lockManager) {
        this.bookingService = bookingService;
        this.lockManager = lockManager;
    }

    @PostMapping("/verify")
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public ResponseEntity<CheckInResponse> verify(@Valid @RequestBody CheckInRequest request) {
        CheckInResponse result = lockManager.runWithKeyLock(
                "qr:" + request.qrToken(),
                () -> bookingService.verifyAndCheckIn(request.qrToken()));
        return ResponseEntity.ok(result);
    }
}
