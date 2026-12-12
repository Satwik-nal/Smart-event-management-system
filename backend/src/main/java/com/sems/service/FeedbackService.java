package com.sems.service;

import com.sems.dto.BookingDTOs.FeedbackRequest;
import com.sems.dto.BookingDTOs.FeedbackResponse;
import com.sems.entity.Event;
import com.sems.entity.Feedback;
import com.sems.entity.User;
import com.sems.entity.enums.BookingStatus;
import com.sems.exception.ResourceNotFoundException;
import com.sems.exception.UnauthorizedException;
import com.sems.repository.BookingRepository;
import com.sems.repository.EventRepository;
import com.sems.repository.FeedbackRepository;
import com.sems.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            EventRepository eventRepository,
            UserRepository userRepository,
            BookingRepository bookingRepository) {
        this.feedbackRepository = feedbackRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public FeedbackResponse submitFeedback(FeedbackRequest req, String attendeeEmail) {
        User attendee = userRepository.findByEmail(attendeeEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Event event = eventRepository.findById(req.eventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        boolean registered = bookingRepository.existsByEventIdAndAttendeeIdAndStatus(
                event.getId(), attendee.getId(), BookingStatus.CONFIRMED);
        if (!registered) {
            throw new UnauthorizedException("You can only rate events you have registered for");
        }

        Feedback feedback = feedbackRepository.findByEventIdAndAttendeeId(event.getId(), attendee.getId())
                .map(existing -> {
                    existing.setRating(req.rating());
                    existing.setComment(req.comment());
                    return existing;
                })
                .orElseGet(() -> new Feedback(event, attendee, req.rating(), req.comment()));

        Feedback saved = feedbackRepository.save(feedback);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FeedbackResponse> getEventFeedback(Long eventId) {
        return feedbackRepository.findByEventIdOrderByCreatedAtDesc(eventId).stream()
                .map(this::toResponse)
                .toList();
    }

    private FeedbackResponse toResponse(Feedback f) {
        return new FeedbackResponse(
                f.getId(),
                f.getEvent().getId(),
                f.getAttendee().getFullName(),
                f.getRating(),
                f.getComment(),
                f.getCreatedAt()
        );
    }
}
