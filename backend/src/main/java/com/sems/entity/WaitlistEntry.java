package com.sems.entity;

import com.sems.entity.enums.WaitlistStatus;
import jakarta.persistence.*;

@Entity
@Table(name = "waitlist_entries")
public class WaitlistEntry extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_tier_id", nullable = false)
    private TicketTier ticketTier;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attendee_id", nullable = false)
    private User attendee;

    @Column(name = "requested_quantity", nullable = false)
    private int requestedQuantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private WaitlistStatus status = WaitlistStatus.WAITING;

    public void promote() {
        this.status = WaitlistStatus.PROMOTED;
    }

    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }

    public TicketTier getTicketTier() { return ticketTier; }
    public void setTicketTier(TicketTier ticketTier) { this.ticketTier = ticketTier; }

    public User getAttendee() { return attendee; }
    public void setAttendee(User attendee) { this.attendee = attendee; }

    public int getRequestedQuantity() { return requestedQuantity; }
    public void setRequestedQuantity(int requestedQuantity) { this.requestedQuantity = requestedQuantity; }

    public WaitlistStatus getStatus() { return status; }
    public void setStatus(WaitlistStatus status) { this.status = status; }
}
