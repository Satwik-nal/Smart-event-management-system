package com.sems.entity;

import com.sems.entity.enums.TicketStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
public class Ticket extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(name = "qr_token", nullable = false, unique = true, length = 100)
    private String qrToken;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketStatus status = TicketStatus.VALID;

    @Column(name = "checked_in_at")
    private LocalDateTime checkedInAt;

    public Ticket() {}

    public Ticket(String qrToken) {
        this.qrToken = qrToken;
        this.status = TicketStatus.VALID;
    }

    public void checkIn() {
        if (this.status == TicketStatus.CANCELLED) {
            throw new IllegalStateException("Cancelled ticket cannot be checked in");
        }
        if (this.status == TicketStatus.CHECKED_IN) {
            throw new IllegalStateException("Ticket already checked in at " + this.checkedInAt);
        }
        this.status = TicketStatus.CHECKED_IN;
        this.checkedInAt = LocalDateTime.now();
    }

    public void cancel() {
        this.status = TicketStatus.CANCELLED;
    }

    public Booking getBooking() { return booking; }
    void setBooking(Booking booking) { this.booking = booking; }

    public String getQrToken() { return qrToken; }
    public TicketStatus getStatus() { return status; }
    public LocalDateTime getCheckedInAt() { return checkedInAt; }
}
