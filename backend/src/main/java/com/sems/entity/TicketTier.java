package com.sems.entity;

import com.sems.exception.SeatUnavailableException;
import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * OOP Encapsulation:
 * Seat counts (totalSeats, availableSeats) are strictly private with NO public setters.
 * Capacity can only be changed through register(int) and cancel(int).
 */
@Entity
@Table(name = "ticket_tiers")
public class TicketTier extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Column(name = "tier_name", nullable = false, length = 80)
    private String tierName;

    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @Column(name = "total_seats", nullable = false)
    private int totalSeats;

    @Column(name = "available_seats", nullable = false)
    private int availableSeats;

    @Version
    private Long version;

    public TicketTier() {}

    public TicketTier(String tierName, BigDecimal basePrice, int totalSeats) {
        if (totalSeats <= 0) {
            throw new IllegalArgumentException("Tier total seats must be positive");
        }
        this.tierName = tierName;
        this.basePrice = basePrice;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
    }

    /** Encapsulated & thread-safe seat reservation: only entry point to decrement availableSeats. */
    public synchronized void register(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Registration seat count must be greater than zero");
        }
        if (this.availableSeats < count) {
            throw new SeatUnavailableException(
                    "Sold out or insufficient seats: only " + this.availableSeats + " left in tier " + this.tierName);
        }
        this.availableSeats -= count;
    }

    /** Encapsulated & thread-safe seat cancellation: only entry point to restore availableSeats. */
    public synchronized void cancel(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Cancellation seat count must be positive");
        }
        this.availableSeats = Math.min(this.totalSeats, this.availableSeats + count);
    }

    public synchronized double getOccupancyRate() {
        if (totalSeats == 0) return 0.0;
        return (double) (totalSeats - availableSeats) / totalSeats;
    }

    public Event getEvent() { return event; }
    void setEvent(Event event) { this.event = event; }

    public String getTierName() { return tierName; }
    public void setTierName(String tierName) { this.tierName = tierName; }

    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }

    public int getTotalSeats() { return totalSeats; }
    public synchronized int getAvailableSeats() { return availableSeats; }
    public Long getVersion() { return version; }
}
