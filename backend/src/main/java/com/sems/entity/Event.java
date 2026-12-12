package com.sems.entity;

import com.sems.entity.enums.EventStatus;
import com.sems.entity.enums.PricingMode;
import com.sems.strategy.PricingStrategy;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * OOP Inheritance & Polymorphism:
 * Abstract base Event extended by Workshop, Hackathon, and CulturalEvent.
 * Each subclass calculates registration fees and enforces event rules polymorphically.
 */
@Entity
@Table(name = "events")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "event_kind", discriminatorType = DiscriminatorType.STRING)
public abstract class Event extends BaseEntity {

    @Column(name = "delivery_mode", nullable = false, length = 20)
    private String deliveryMode = "IN_PERSON"; // IN_PERSON or VIRTUAL

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(length = 255)
    private String tags;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EventStatus status = EventStatus.PUBLISHED;

    @Enumerated(EnumType.STRING)
    @Column(name = "pricing_mode", nullable = false, length = 30)
    private PricingMode pricingMode = PricingMode.DYNAMIC;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "venue_id")
    private Venue venue;

    @Column(name = "hall_name", length = 120)
    private String hallName;

    @Column(length = 80)
    private String platform;

    @Column(name = "stream_url", length = 500)
    private String streamUrl;

    @Column(name = "reminder_sent", nullable = false)
    private boolean reminderSent = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organizer_id", nullable = false)
    private Organizer organizer;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TicketTier> ticketTiers = new ArrayList<>();

    protected Event() {}

    public void addTicketTier(TicketTier tier) {
        tier.setEvent(this);
        this.ticketTiers.add(tier);
    }

    /** Polymorphic fee calculation per concrete event type (Workshop / Hackathon / CulturalEvent). */
    public abstract BigDecimal calculateFee(TicketTier tier, int quantity, PricingStrategy strategy);

    /** Polymorphic rules summary per concrete event type. */
    public abstract String getEventRules();

    public abstract String getEventKind();

    public String getLocationSummary() {
        if ("VIRTUAL".equalsIgnoreCase(deliveryMode)) {
            return "Online via " + (platform != null ? platform : "Live Stream");
        }
        if (venue != null) {
            return venue.getName() + (hallName != null ? " (" + hallName + ")" : "") + ", " + venue.getCity();
        }
        return "TBA";
    }

    public String getDeliveryMode() { return deliveryMode; }
    public void setDeliveryMode(String deliveryMode) { this.deliveryMode = deliveryMode; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }

    public PricingMode getPricingMode() { return pricingMode; }
    public void setPricingMode(PricingMode pricingMode) { this.pricingMode = pricingMode; }

    public Venue getVenue() { return venue; }
    public void setVenue(Venue venue) { this.venue = venue; }

    public String getHallName() { return hallName; }
    public void setHallName(String hallName) { this.hallName = hallName; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getStreamUrl() { return streamUrl; }
    public void setStreamUrl(String streamUrl) { this.streamUrl = streamUrl; }

    public boolean isReminderSent() { return reminderSent; }
    public void setReminderSent(boolean reminderSent) { this.reminderSent = reminderSent; }

    public Organizer getOrganizer() { return organizer; }
    public void setOrganizer(Organizer organizer) { this.organizer = organizer; }

    public List<TicketTier> getTicketTiers() { return ticketTiers; }
}
