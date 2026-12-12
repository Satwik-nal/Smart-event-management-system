package com.sems.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "feedbacks")
public class Feedback extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attendee_id", nullable = false)
    private User attendee;

    @Column(nullable = false)
    private int rating;

    @Column(columnDefinition = "TEXT")
    private String comment;

    public Feedback() {}

    public Feedback(Event event, User attendee, int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        this.event = event;
        this.attendee = attendee;
        this.rating = rating;
        this.comment = comment;
    }

    public Event getEvent() { return event; }
    public User getAttendee() { return attendee; }
    public int getRating() { return rating; }
    public void setRating(int rating) {
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("Rating must be 1..5");
        this.rating = rating;
    }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
