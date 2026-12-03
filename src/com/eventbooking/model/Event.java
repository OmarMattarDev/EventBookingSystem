
package com.eventbooking.model;

import com.eventbooking.model.enums.EventType;
import com.eventbooking.model.enums.EventStatus;

import java.time.LocalDateTime;
import java.util.Objects;

public class Event {

    // Fields
    private Integer eventId;
    private Integer venueId;
    private String eventName;
    private String description;
    private EventType eventType;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private EventStatus eventStatus;
    private LocalDateTime createdAt;

    // Constructor for new events
    public Event(Integer venueId, String eventName,
                 String description, EventType eventType,
                 LocalDateTime startDate, LocalDateTime endDate) {

        setVenueId(venueId);
        setEventName(eventName);
        setDescription(description);
        setEventType(eventType);
        setStartDate(startDate);
        setEndDate(endDate);

        this.eventStatus = EventStatus.SCHEDULED;
        this.createdAt = LocalDateTime.now();
    }

    // Constructor for database mapping
    public Event(Integer eventId, Integer venueId,
                 String eventName, String description,
                 EventType eventType,
                 LocalDateTime startDate, LocalDateTime endDate,
                 EventStatus eventStatus,
                 LocalDateTime createdAt) {

        if (eventId == null || eventId <= 0) {
            throw new IllegalArgumentException("Invalid event ID.");
        }

        this.eventId = eventId;

        setVenueId(venueId);
        setEventName(eventName);
        setDescription(description);
        setEventType(eventType);
        setStartDate(startDate);
        setEndDate(endDate);
        setEventStatus(eventStatus);

        validateCreatedAt(createdAt);
        this.createdAt = createdAt;
    }

    // Getters
    public Integer getEventId() {
        return eventId;
    }

    public Integer getVenueId() {
        return venueId;
    }

    public String getEventName() {
        return eventName;
    }

    public String getDescription() {
        return description;
    }

    public EventType getEventType() {
        return eventType;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public EventStatus getEventStatus() {
        return eventStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Setters
    public void setVenueId(Integer venueId) {
        if (venueId == null || venueId <= 0) {
            throw new IllegalArgumentException("Invalid venue ID.");
        }

        this.venueId = venueId;
    }

    public void setEventName(String eventName) {
        validateEventName(eventName);
        this.eventName = eventName.trim();
    }

    public void setDescription(String description) {
        this.description = description == null
                ? null : description.trim();
    }

    public void setEventType(EventType eventType) {
        if (eventType == null) {
            throw new IllegalArgumentException(
                    "Event type cannot be null.");
        }

        this.eventType = eventType;
    }

    public void setStartDate(LocalDateTime startDate) {
        if (startDate == null) {
            throw new IllegalArgumentException(
                    "Start date must not be null.");
        }

        if (this.endDate != null && !this.endDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                    "Start date must be before end date.");
        }

        this.startDate = startDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        if (endDate == null) {
            throw new IllegalArgumentException(
                    "End date must not be null.");
        }

        if (this.startDate != null && !endDate.isAfter(this.startDate)) {
            throw new IllegalArgumentException(
                    "End date must be after start date.");
        }

        this.endDate = endDate;
    }

    public void setEventStatus(EventStatus eventStatus) {
        if (eventStatus == null) {
            throw new IllegalArgumentException(
                    "Event status cannot be null.");
        }

        this.eventStatus = eventStatus;
    }

    // Validation Methods
    private void validateEventName(String eventName) {

        if (eventName == null || eventName.isBlank()) {
            throw new IllegalArgumentException(
                    "Event name cannot be empty.");
        }

        if (eventName.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Event name cannot exceed 150 characters.");
        }
    }

    private void validateCreatedAt(LocalDateTime createdAt) {

        if (createdAt == null) {
            throw new IllegalArgumentException(
                    "Created date cannot be null.");
        }
    }

    // Business Methods
    public boolean isScheduled() {
        return eventStatus == EventStatus.SCHEDULED;
    }

    public boolean isCancelled() {
        return eventStatus == EventStatus.CANCELLED;
    }

    public boolean isCompleted() {
        return eventStatus == EventStatus.COMPLETED;
    }

    public void cancel() {
        eventStatus = EventStatus.CANCELLED;
    }

    public void complete() {
        eventStatus = EventStatus.COMPLETED;
    }

    public void reschedule(LocalDateTime newStartDate, LocalDateTime newEndDate) {
        if (newStartDate == null || newEndDate == null) {
            throw new IllegalArgumentException("Dates must not be null.");
        }

        if (!newEndDate.isAfter(newStartDate)) {
            throw new IllegalArgumentException("End date must be after start date.");
        }

        this.startDate = newStartDate;
        this.endDate = newEndDate;
    }

    // Object Methods
    @Override
    public String toString() {
        return "Event{" +
                "eventId=" + eventId +
                ", venueId=" + venueId +
                ", eventName='" + eventName + '\'' +
                ", description='" + description + '\'' +
                ", eventType=" + eventType +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", eventStatus=" + eventStatus +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Event)) {
            return false;
        }

        Event event = (Event) obj;

        return eventId != null
                && eventId.equals(event.eventId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(eventId);
    }
}
