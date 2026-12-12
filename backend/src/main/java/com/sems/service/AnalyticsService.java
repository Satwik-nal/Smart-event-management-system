package com.sems.service;

import com.sems.dto.BookingDTOs.EventMetric;
import com.sems.dto.BookingDTOs.OrganizerAnalyticsResponse;
import com.sems.entity.Booking;
import com.sems.entity.Event;
import com.sems.entity.Feedback;
import com.sems.entity.TicketTier;
import com.sems.entity.User;
import com.sems.entity.enums.BookingStatus;
import com.sems.entity.enums.TicketStatus;
import com.sems.exception.ResourceNotFoundException;
import com.sems.repository.BookingRepository;
import com.sems.repository.EventRepository;
import com.sems.repository.FeedbackRepository;
import com.sems.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AnalyticsService {

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final FeedbackRepository feedbackRepository;

    public AnalyticsService(
            EventRepository eventRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository,
            FeedbackRepository feedbackRepository) {
        this.eventRepository = eventRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.feedbackRepository = feedbackRepository;
    }

    public OrganizerAnalyticsResponse getOrganizerSummary(String organizerEmail) {
        User organizer = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found"));

        List<Event> events = eventRepository.findByOrganizerIdOrderByStartTimeDesc(organizer.getId());
        List<Booking> allBookings = bookingRepository.findByEventOrganizerId(organizer.getId());

        return buildSummary(events, allBookings);
    }

    public OrganizerAnalyticsResponse getPlatformSummary() {
        return buildSummary(eventRepository.findAll(), bookingRepository.findAll());
    }

    private OrganizerAnalyticsResponse buildSummary(List<Event> events, List<Booking> bookings) {
        int totalRegistrations = 0;
        int totalAttendance = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        List<EventMetric> breakdown = new ArrayList<>();
        List<Double> ratedEvents = new ArrayList<>();

        for (Event event : events) {
            int capacity = event.getTicketTiers().stream().mapToInt(TicketTier::getTotalSeats).sum();
            int available = event.getTicketTiers().stream().mapToInt(TicketTier::getAvailableSeats).sum();
            int registrations = capacity - available;

            BigDecimal eventRevenue = bookings.stream()
                    .filter(b -> b.getEvent().getId().equals(event.getId()) && b.getStatus() == BookingStatus.CONFIRMED)
                    .map(Booking::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            int attendance = (int) bookings.stream()
                    .filter(b -> b.getEvent().getId().equals(event.getId()) && b.getStatus() == BookingStatus.CONFIRMED)
                    .flatMap(b -> b.getTickets().stream())
                    .filter(t -> t.getStatus() == TicketStatus.CHECKED_IN)
                    .count();

            List<Feedback> feedbacks = feedbackRepository.findByEventIdOrderByCreatedAtDesc(event.getId());
            double avgRating = feedbacks.isEmpty() ? 0.0
                    : Math.round(feedbacks.stream().mapToInt(Feedback::getRating).average().orElse(0.0) * 10.0) / 10.0;
            if (!feedbacks.isEmpty()) ratedEvents.add(avgRating);

            totalRegistrations += registrations;
            totalAttendance += attendance;
            totalRevenue = totalRevenue.add(eventRevenue);

            double occ = capacity == 0 ? 0.0 : Math.round((registrations * 1000.0) / capacity) / 10.0;
            breakdown.add(new EventMetric(
                    event.getId(),
                    event.getEventKind(),
                    event.getTitle(),
                    capacity,
                    registrations,
                    attendance,
                    occ,
                    avgRating,
                    eventRevenue
            ));
        }

        double overallRating = ratedEvents.isEmpty() ? 0.0
                : Math.round(ratedEvents.stream().mapToDouble(Double::doubleValue).average().orElse(0.0) * 10.0) / 10.0;

        return new OrganizerAnalyticsResponse(
                events.size(),
                totalRegistrations,
                totalAttendance,
                overallRating,
                totalRevenue,
                breakdown
        );
    }
}
