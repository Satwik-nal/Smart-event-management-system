package com.sems.service;

import com.sems.dto.EventDTOs.CreateEventRequest;
import com.sems.dto.EventDTOs.EventResponse;
import com.sems.entity.Event;

import java.time.LocalDate;
import java.util.List;

public interface EventService {
    List<EventResponse> getPublishedEvents(String category, Long venueId, LocalDate date, String query);
    EventResponse getEventById(Long id);
    EventResponse createEvent(CreateEventRequest request, String organizerEmail);
    List<EventResponse> getOrganizerEvents(String organizerEmail);
    EventResponse toResponse(Event event);
}
