package com.sems.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification_logs")
public class NotificationLog extends BaseEntity {

    @Column(nullable = false, length = 20)
    private String channel; // EMAIL, SMS

    @Column(nullable = false, length = 180)
    private String recipient;

    @Column(nullable = false, length = 200)
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt = LocalDateTime.now();

    public NotificationLog() {}

    public NotificationLog(String channel, String recipient, String subject, String message) {
        this.channel = channel;
        this.recipient = recipient;
        this.subject = subject;
        this.message = message;
        this.sentAt = LocalDateTime.now();
    }

    public String getChannel() { return channel; }
    public String getRecipient() { return recipient; }
    public String getSubject() { return subject; }
    public String getMessage() { return message; }
    public LocalDateTime getSentAt() { return sentAt; }
}
