package com.sems.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sems.dto.EventDTOs.EventResponse;
import com.sems.entity.Attendee;
import com.sems.entity.Booking;
import com.sems.entity.Event;
import com.sems.entity.User;
import com.sems.entity.enums.EventStatus;
import com.sems.repository.BookingRepository;
import com.sems.repository.EventRepository;
import com.sems.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Smart Recommendation Engine:
 * Scores published events against an attendee's profile interests and past booking categories/tags.
 */
@Service
@Transactional(readOnly = true)
public class RecommendationService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final EventService eventService;
    private final ObjectMapper objectMapper;

    public RecommendationService(
            EventRepository eventRepository,
            UserRepository userRepository,
            BookingRepository bookingRepository,
            EventService eventService,
            ObjectMapper objectMapper) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.eventService = eventService;
        this.objectMapper = objectMapper;
    }

    public List<EventResponse> recommendForUser(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        Set<String> preferredTokens = new HashSet<>();

        if (user instanceof Attendee attendee && attendee.getInterestsJson() != null) {
            try {
                List<String> interests = objectMapper.readValue(
                        attendee.getInterestsJson(), new TypeReference<>() {});
                interests.forEach(s -> preferredTokens.add(s.toLowerCase()));
            } catch (Exception ignored) {}
        }

        Set<Long> alreadyBookedEventIds = new HashSet<>();
        if (user != null) {
            for (Booking booking : bookingRepository.findByAttendeeIdOrderByCreatedAtDesc(user.getId())) {
                alreadyBookedEventIds.add(booking.getEvent().getId());
                preferredTokens.add(booking.getEvent().getCategory().toLowerCase());
                addTags(preferredTokens, booking.getEvent().getTags());
            }
        }

        return eventRepository.findByStatusOrderByStartTimeAsc(EventStatus.PUBLISHED).stream()
                .filter(e -> !alreadyBookedEventIds.contains(e.getId()))
                .sorted(Comparator.comparingInt((Event e) -> scoreEvent(e, preferredTokens)).reversed())
                .limit(4)
                .map(eventService::toResponse)
                .toList();
    }

    private int scoreEvent(Event event, Set<String> preferredTokens) {
        int score = 0;
        if (preferredTokens.contains(event.getCategory().toLowerCase())) {
            score += 3;
        }
        Set<String> eventTags = new HashSet<>();
        addTags(eventTags, event.getTags());
        for (String tag : eventTags) {
            if (preferredTokens.contains(tag)) {
                score += 2;
            }
        }
        return score;
    }

    private void addTags(Set<String> target, String csvTags) {
        if (csvTags == null || csvTags.isBlank()) return;
        for (String t : csvTags.split(",")) {
            target.add(t.trim().toLowerCase());
        }
    }
}
