package com.sems.service;

import com.sems.entity.Booking;
import com.sems.entity.Event;
import com.sems.entity.enums.BookingStatus;
import com.sems.exception.ResourceNotFoundException;
import com.sems.repository.BookingRepository;
import com.sems.repository.EventRepository;
import com.sems.strategy.NotificationService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Sends automated Email & SMS reminders before upcoming events.
 */
@Service
public class EventReminderScheduler {

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    private final List<NotificationService> notificationServices;

    public EventReminderScheduler(
            EventRepository eventRepository,
            BookingRepository bookingRepository,
            List<NotificationService> notificationServices) {
        this.eventRepository = eventRepository;
        this.bookingRepository = bookingRepository;
        this.notificationServices = notificationServices;
    }

    @Scheduled(fixedRate = 300000) // Runs every 5 minutes
    @Transactional
    public void sendUpcomingEventReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Event> upcoming = eventRepository.findEventsNeedingReminder(now, now.plusHours(24));
        for (Event event : upcoming) {
            dispatchRemindersForEvent(event);
        }
    }

    @Transactional
    public int triggerManualReminders(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        return dispatchRemindersForEvent(event);
    }

    private int dispatchRemindersForEvent(Event event) {
        List<Booking> confirmed = bookingRepository.findByEventIdAndStatus(event.getId(), BookingStatus.CONFIRMED);
        for (Booking booking : confirmed) {
            String msg = "Reminder: '" + event.getTitle() + "' starts at "
                    + event.getStartTime() + " (" + event.getLocationSummary()
                    + "). Bring your QR pass: " + booking.getBookingReference();
            for (NotificationService service : notificationServices) {
                String recipient = "SMS".equals(service.getChannel()) && booking.getAttendee().getPhone() != null
                        ? booking.getAttendee().getPhone()
                        : booking.getAttendee().getEmail();
                service.send(recipient, "Event Reminder: " + event.getTitle(), msg);
            }
        }
        event.setReminderSent(true);
        eventRepository.save(event);
        return confirmed.size();
    }
}
