package com.sems.controller;

import com.sems.dto.BookingDTOs.*;
import com.sems.exception.ResourceNotFoundException;
import com.sems.repository.BookingRepository;
import com.sems.service.BookingService;
import com.sems.service.ConcurrencyLockManager;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final BookingRepository bookingRepository;
    private final ConcurrencyLockManager lockManager;

    public BookingController(
            BookingService bookingService,
            BookingRepository bookingRepository,
            ConcurrencyLockManager lockManager) {
        this.bookingService = bookingService;
        this.bookingRepository = bookingRepository;
        this.lockManager = lockManager;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody CreateBookingRequest request,
            Authentication auth) {
        BookingResponse response = lockManager.runWithTierLock(
                request.tierId(),
                () -> bookingService.createBooking(request, auth.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long id,
            Authentication auth) {
        Long tierId = bookingRepository.findTierIdById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        BookingResponse response = lockManager.runWithTierLock(
                tierId,
                () -> bookingService.cancelBooking(id, auth.getName()));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<BookingResponse>> getMyBookings(Authentication auth) {
        return ResponseEntity.ok(bookingService.getMyBookings(auth.getName()));
    }

    @PostMapping("/waitlist")
    public ResponseEntity<Map<String, String>> joinWaitlist(
            @Valid @RequestBody WaitlistRequest request,
            Authentication auth) {
        bookingService.joinWaitlist(request, auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Added to smart waitlist. You will be automatically registered if a seat opens!"));
    }

    @GetMapping("/waitlist/my")
    public ResponseEntity<List<WaitlistResponse>> getMyWaitlist(Authentication auth) {
        return ResponseEntity.ok(bookingService.getMyWaitlist(auth.getName()));
    }
}
