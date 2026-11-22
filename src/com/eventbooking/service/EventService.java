
package com.eventbooking.service;

import com.eventbooking.dao.EventDAO;
import com.eventbooking.model.Event;
import com.eventbooking.model.enums.EventStatus;
import com.eventbooking.model.enums.EventType;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class EventService {

    private final EventDAO eventDAO;

    public EventService(Connection connection) {
        this.eventDAO = new EventDAO(connection);
    }

    // ==================== CRUD OPERATIONS ====================

    // Add Event
    public int addEvent(Event event) throws SQLException {

        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null.");
        }

        if (event.getVenueId() == null || event.getVenueId() <= 0) {
            throw new IllegalArgumentException("Invalid venue ID.");
        }

        if (event.getEventName() == null ||
                event.getEventName().isBlank()) {
            throw new IllegalArgumentException("Event name cannot be blank.");
        }

        if (event.getEventType() == null) {
            throw new IllegalArgumentException("Event type cannot be null.");
        }

        validateEventDates(event);

        return eventDAO.addEvent(event);
    }

    // Get Event By ID
    public Event getEventById(int eventId) throws SQLException {

        if (eventId <= 0) {
            throw new IllegalArgumentException("Invalid event ID.");
        }

        return eventDAO.getEventById(eventId);
    }

    // Get All Events
    public List<Event> getAllEvents() throws SQLException {
        return eventDAO.getAllEvents();
    }

    // Get Events By Venue ID
    public List<Event> getEventsByVenueId(int venueId)
            throws SQLException {

        if (venueId <= 0) {
            throw new IllegalArgumentException("Invalid venue ID.");
        }

        return eventDAO.getEventsByVenueId(venueId);
    }

    // Get Events By Status
    public List<Event> getEventsByStatus(EventStatus status)
            throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null.");
        }

        return eventDAO.getEventsByStatus(status);
    }

    // Update Event
    public boolean updateEvent(Event event) throws SQLException {

        if (event == null || event.getEventId() == null ||
                event.getEventId() <= 0) {
            throw new IllegalArgumentException("Invalid event.");
        }

        if (event.getVenueId() == null || event.getVenueId() <= 0) {
            throw new IllegalArgumentException("Invalid venue ID.");
        }

        if (event.getEventName() == null ||
                event.getEventName().isBlank()) {
            throw new IllegalArgumentException("Event name cannot be blank.");
        }

        if (event.getEventType() == null) {
            throw new IllegalArgumentException("Event type cannot be null.");
        }

        Event existingEvent = getEventById(event.getEventId());

        if (existingEvent == null) {
            return false;
        }

        validateEventDates(event);

        return eventDAO.updateEvent(event);
    }

    // Delete Event
    public boolean deleteEvent(int eventId) throws SQLException {

        if (eventId <= 0) {
            throw new IllegalArgumentException("Invalid event ID.");
        }

        return eventDAO.deleteEvent(eventId);
    }

    // ==================== BUSINESS OPERATIONS ====================

    // Cancel Event
    public boolean cancelEvent(int eventId) throws SQLException {

        Event event = getEventById(eventId);

        if (event == null) {
            return false;
        }

        if (event.getEventStatus() != EventStatus.SCHEDULED) {
            throw new IllegalStateException(
                    "Only scheduled events can be cancelled.");
        }

        event.cancel();

        return eventDAO.updateEvent(event);
    }

    // Complete Event
    public boolean completeEvent(int eventId) throws SQLException {

        Event event = getEventById(eventId);

        if (event == null) {
            return false;
        }

        if (event.getEventStatus() != EventStatus.SCHEDULED) {
            throw new IllegalStateException(
                    "Only scheduled events can be completed.");
        }

        if (event.getEndDate().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "Event cannot be completed before its end date.");
        }

        event.complete();

        return eventDAO.updateEvent(event);
    }

    // Validate Event Dates
    private void validateEventDates(Event event) {

        if (event.getStartDate() == null ||
                event.getEndDate() == null) {
            throw new IllegalArgumentException(
                    "Event dates cannot be null.");
        }

        if (!event.getEndDate().isAfter(event.getStartDate())) {
            throw new IllegalArgumentException(
                    "End date must be after start date.");
        }
    }

    // ==================== STREAM API OPERATIONS ====================

    // Search Events By Name
    public List<Event> searchEventsByName(String name)
            throws SQLException {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank.");
        }

        String keyword = name.trim().toLowerCase(Locale.ROOT);

        return getAllEvents()
                .stream()
                .filter(event ->
                        event.getEventName()
                                .toLowerCase(Locale.ROOT)
                                .contains(keyword))
                .toList();
    }

    // Get Events By Type
    public List<Event> getEventsByType(EventType type)
            throws SQLException {

        if (type == null) {
            throw new IllegalArgumentException("Type cannot be null.");
        }

        return getAllEvents()
                .stream()
                .filter(event -> event.getEventType() == type)
                .toList();
    }

    // Get Upcoming Events
    public List<Event> getUpcomingEvents() throws SQLException {

        LocalDateTime now = LocalDateTime.now();

        return getAllEvents()
                .stream()
                .filter(Event::isScheduled)
                .filter(event -> event.getStartDate().isAfter(now))
                .sorted(Comparator.comparing(Event::getStartDate))
                .toList();
    }

    // Get Events Sorted By Start Date
    public List<Event> getEventsSortedByStartDate()
            throws SQLException {

        return getAllEvents()
                .stream()
                .sorted(Comparator.comparing(Event::getStartDate))
                .toList();
    }

    // Get Events Sorted By Name
    public List<Event> getEventsSortedByName() throws SQLException {

        return getAllEvents()
                .stream()
                .sorted(
                        Comparator.comparing(
                                Event::getEventName,
                                String.CASE_INSENSITIVE_ORDER
                        )
                )
                .toList();
    }

    // Get Event Names
    public List<String> getEventNames() throws SQLException {

        return getAllEvents()
                .stream()
                .map(Event::getEventName)
                .toList();
    }

    // Group Events By Type
    public Map<EventType, List<Event>> groupEventsByType()
            throws SQLException {

        return getAllEvents()
                .stream()
                .collect(
                        Collectors.groupingBy(Event::getEventType)
                );
    }

    // Group Events By Status
    public Map<EventStatus, List<Event>> groupEventsByStatus()
            throws SQLException {

        return getAllEvents()
                .stream()
                .collect(
                        Collectors.groupingBy(Event::getEventStatus)
                );
    }

    // Get Event Count By Type
    public Map<EventType, Long> getEventCountByType()
            throws SQLException {

        return getAllEvents()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                Event::getEventType,
                                Collectors.counting()
                        )
                );
    }

    // ==================== STATISTICS ====================

    // Get Total Events Count
    public int getEventCount() throws SQLException {
        return getAllEvents().size();
    }

    // Get Scheduled Events Count
    public long getScheduledEventCount() throws SQLException {

        return getAllEvents()
                .stream()
                .filter(Event::isScheduled)
                .count();
    }

    // Get Canceled Events Count
    public long getCancelledEventCount() throws SQLException {

        return getAllEvents()
                .stream()
                .filter(event ->
                        event.getEventStatus() == EventStatus.CANCELLED)
                .count();
    }

    // Get Completed Events Count
    public long getCompletedEventCount() throws SQLException {

        return getAllEvents()
                .stream()
                .filter(event ->
                        event.getEventStatus() == EventStatus.COMPLETED)
                .count();
    }
}
