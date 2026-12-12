package com.sems.service;

import com.sems.dto.BookingDTOs.*;
import java.util.List;

public interface BookingService {
    BookingResponse createBooking(CreateBookingRequest request, String attendeeEmail);
    BookingResponse cancelBooking(Long bookingId, String attendeeEmail);
    List<BookingResponse> getMyBookings(String attendeeEmail);
    void joinWaitlist(WaitlistRequest request, String attendeeEmail);
    List<WaitlistResponse> getMyWaitlist(String attendeeEmail);
    CheckInResponse verifyAndCheckIn(String qrToken);
}
