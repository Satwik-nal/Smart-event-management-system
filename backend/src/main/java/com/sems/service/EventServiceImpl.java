package com.sems.service;

import com.sems.dto.EventDTOs.*;
import com.sems.entity.*;
import com.sems.entity.enums.EventStatus;
import com.sems.exception.ResourceNotFoundException;
import com.sems.exception.UnauthorizedException;
import com.sems.exception.VenueClashException;
import com.sems.repository.EventRepository;
import com.sems.repository.FeedbackRepository;
import com.sems.repository.UserRepository;
import com.sems.repository.VenueRepository;
import com.sems.strategy.PricingStrategy;
import com.sems.strategy.PricingStrategyFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final VenueRepository venueRepository;
    private final FeedbackRepository feedbackRepository;
    private final PricingStrategyFactory pricingFactory;

    public EventServiceImpl(
            EventRepository eventRepository,
            UserRepository userRepository,
            VenueRepository venueRepository,
            FeedbackRepository feedbackRepository,
            PricingStrategyFactory pricingFactory) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.venueRepository = venueRepository;
        this.feedbackRepository = feedbackRepository;
        this.pricingFactory = pricingFactory;
    }

    @Override
    public List<EventResponse> getPublishedEvents(String category, Long venueId, LocalDate date, String query) {
        return eventRepository.findByStatusOrderByStartTimeAsc(EventStatus.PUBLISHED).stream()
                .filter(e -> category == null || category.isBlank() || e.getCategory().equalsIgnoreCase(category))
                .filter(e -> venueId == null || (e.getVenue() != null && e.getVenue().getId().equals(venueId)))
                .filter(e -> date == null || e.getStartTime().toLocalDate().equals(date))
                .filter(e -> query == null || query.isBlank()
                        || e.getTitle().toLowerCase().contains(query.toLowerCase())
                        || e.getEventKind().toLowerCase().contains(query.toLowerCase())
                        || (e.getTags() != null && e.getTags().toLowerCase().contains(query.toLowerCase())))
                .map(this::toResponse)
                .toList();
    }

    @Override
    public EventResponse getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + id));
        return toResponse(event);
    }

    @Override
    @Transactional
    public EventResponse createEvent(CreateEventRequest req, String organizerEmail) {
        User user = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + organizerEmail));
        if (!(user instanceof Organizer organizer)) {
            throw new UnauthorizedException("Only organizers can create events");
        }
        if (!req.endTime().isAfter(req.startTime())) {
            throw new IllegalArgumentException("Event end time must be after start time");
        }

        // Smart Venue Clash Detection for In-Person events
        Venue venue = null;
        String hallName = null;
        if ("IN_PERSON".equalsIgnoreCase(req.deliveryMode())) {
            Long vid = req.venueId() != null ? req.venueId() : 1L;
            venue = venueRepository.findById(vid)
                    .orElseThrow(() -> new ResourceNotFoundException("Venue not found: " + vid));
            hallName = (req.hallName() != null && !req.hallName().isBlank()) ? req.hallName().trim() : "Main Hall";

            List<Event> clashes = eventRepository.findClashingEvents(
                    venue.getId(), hallName, req.startTime(), req.endTime());
            if (!clashes.isEmpty()) {
                Event clash = clashes.get(0);
                throw new VenueClashException(
                        "Venue clash detected: " + venue.getName() + " (" + hallName + ") is already booked by '"
                                + clash.getTitle() + "' from " + clash.getStartTime() + " to " + clash.getEndTime());
            }
        }

        // Polymorphic Event Instantiation: Workshop, Hackathon, or CulturalEvent
        Event event = switch (req.eventKind().toUpperCase()) {
            case "HACKATHON" -> {
                Hackathon h = new Hackathon();
                h.setTheme(req.theme() != null && !req.theme().isBlank() ? req.theme() : "Open Innovation");
                h.setMinTeamSize(req.minTeamSize() != null ? req.minTeamSize() : 2);
                h.setMaxTeamSize(req.maxTeamSize() != null ? req.maxTeamSize() : 4);
                h.setPrizePool(req.prizePool() != null ? req.prizePool() : new BigDecimal("50000.00"));
                yield h;
            }
            case "CULTURAL" -> {
                CulturalEvent c = new CulturalEvent();
                c.setHeadliner(req.headliner() != null && !req.headliner().isBlank() ? req.headliner() : "Live Performers");
                c.setAgeRestriction(req.ageRestriction() != null && !req.ageRestriction().isBlank() ? req.ageRestriction() : "All Ages");
                yield c;
            }
            default -> {
                Workshop w = new Workshop();
                w.setInstructorName(req.instructorName() != null && !req.instructorName().isBlank()
                        ? req.instructorName() : organizer.getFullName());
                w.setMaterialFee(req.materialFee() != null ? req.materialFee() : new BigDecimal("50.00"));
                yield w;
            }
        };

        event.setDeliveryMode(req.deliveryMode().toUpperCase());
        event.setTitle(req.title());
        event.setDescription(req.description());
        event.setCategory(req.category());
        event.setTags(req.tags());
        event.setStartTime(req.startTime());
        event.setEndTime(req.endTime());
        event.setStatus(EventStatus.PUBLISHED);
        event.setPricingMode(req.pricingMode());
        event.setOrganizer(organizer);
        event.setVenue(venue);
        event.setHallName(hallName);
        if ("VIRTUAL".equalsIgnoreCase(req.deliveryMode())) {
            event.setPlatform(req.platform() != null && !req.platform().isBlank() ? req.platform() : "Zoom");
            event.setStreamUrl(req.streamUrl() != null && !req.streamUrl().isBlank()
                    ? req.streamUrl() : "https://stream.sems.io/live");
        }

        for (TicketTierInput tierInput : req.tiers()) {
            event.addTicketTier(new TicketTier(
                    tierInput.tierName(),
                    tierInput.basePrice(),
                    tierInput.totalSeats()));
        }

        return toResponse(eventRepository.save(event));
    }

    @Override
    public List<EventResponse> getOrganizerEvents(String organizerEmail) {
        User user = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return eventRepository.findByOrganizerIdOrderByStartTimeDesc(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public EventResponse toResponse(Event event) {
        PricingStrategy strategy = pricingFactory.getStrategy(event.getPricingMode());
        List<TicketTierResponse> tierResponses = event.getTicketTiers().stream()
                .map(t -> {
                    BigDecimal dynamicPrice = strategy.calculateUnitPrice(event, t);
                    double occupancyPct = Math.round(t.getOccupancyRate() * 1000.0) / 10.0;
                    return new TicketTierResponse(
                            t.getId(),
                            t.getTierName(),
                            t.getBasePrice(),
                            dynamicPrice,
                            strategy.getLabel(),
                            t.getTotalSeats(),
                            t.getAvailableSeats(),
                            occupancyPct
                    );
                })
                .toList();

        List<Feedback> feedbacks = feedbackRepository.findByEventIdOrderByCreatedAtDesc(event.getId());
        double avgRating = feedbacks.isEmpty() ? 0.0
                : Math.round(feedbacks.stream().mapToInt(Feedback::getRating).average().orElse(0.0) * 10.0) / 10.0;

        return new EventResponse(
                event.getId(),
                event.getEventKind(),
                event.getDeliveryMode(),
                event.getTitle(),
                event.getDescription(),
                event.getCategory(),
                event.getTags(),
                event.getStartTime(),
                event.getEndTime(),
                event.getStatus().name(),
                event.getPricingMode(),
                event.getVenue() != null ? event.getVenue().getId() : null,
                event.getHallName(),
                event.getLocationSummary(),
                event.getEventRules(),
                event.getOrganizer().getOrganizationName(),
                event.isReminderSent(),
                avgRating,
                feedbacks.size(),
                tierResponses
        );
    }
}
