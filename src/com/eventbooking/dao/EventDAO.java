
package com.eventbooking.dao;

import com.eventbooking.model.Event;
import com.eventbooking.model.enums.EventStatus;
import com.eventbooking.model.enums.EventType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventDAO {

    private final Connection connection;

    public EventDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null");
        }

        this.connection = connection;
    }

    // Add Event

    public int addEvent(Event event) throws SQLException {

        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }

        String sql = """
                INSERT INTO events
                (venue_id, event_name, description, event_type,
                 start_date, end_date, event_status)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, event.getVenueId());
            ps.setString(2, event.getEventName());
            ps.setString(3, event.getDescription());
            ps.setString(4, event.getEventType().name());
            ps.setTimestamp(5, Timestamp.valueOf(event.getStartDate()));
            ps.setTimestamp(6, Timestamp.valueOf(event.getEndDate()));
            ps.setString(7, event.getEventStatus().name());

            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating event failed");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }

                throw new SQLException(
                        "Creating event failed, no ID obtained"
                );
            }
        }
    }

    // Get Event By ID

    public Event getEventById(int eventId) throws SQLException {

        if (eventId <= 0) {
            throw new IllegalArgumentException("Event ID must be positive");
        }

        String sql = """
                SELECT *
                FROM events
                WHERE event_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, eventId);

            try (ResultSet resultSet = ps.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToEvent(resultSet);
                }

                return null;
            }
        }
    }

    // Get All Events

    public List<Event> getAllEvents() throws SQLException {

        String sql = """
                SELECT *
                FROM events
                """;

        List<Event> events = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {

            while (resultSet.next()) {
                events.add(mapResultSetToEvent(resultSet));
            }
        }

        return events;
    }

    // Get Events By Venue ID

    public List<Event> getEventsByVenueId(int venueId) throws SQLException {

        if (venueId <= 0) {
            throw new IllegalArgumentException("Venue ID must be positive");
        }

        String sql = """
                SELECT *
                FROM events
                WHERE venue_id = ?
                """;

        List<Event> events = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, venueId);

            try (ResultSet resultSet = ps.executeQuery()) {

                while (resultSet.next()) {
                    events.add(mapResultSetToEvent(resultSet));
                }
            }
        }

        return events;
    }

    // Get Events By Status

    public List<Event> getEventsByStatus(EventStatus eventStatus)
            throws SQLException {

        if (eventStatus == null) {
            throw new IllegalArgumentException("Event status cannot be null");
        }

        String sql = """
                SELECT *
                FROM events
                WHERE event_status = ?
                """;

        List<Event> events = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, eventStatus.name());

            try (ResultSet resultSet = ps.executeQuery()) {

                while (resultSet.next()) {
                    events.add(mapResultSetToEvent(resultSet));
                }
            }
        }

        return events;
    }

    // Update Event

    public boolean updateEvent(Event event) throws SQLException {

        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }

        if (event.getEventId() == null || event.getEventId() <= 0) {
            throw new IllegalArgumentException("Invalid event ID");
        }

        String sql = """
                UPDATE events
                SET venue_id = ?,
                    event_name = ?,
                    description = ?,
                    event_type = ?,
                    start_date = ?,
                    end_date = ?,
                    event_status = ?
                WHERE event_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, event.getVenueId());
            ps.setString(2, event.getEventName());
            ps.setString(3, event.getDescription());
            ps.setString(4, event.getEventType().name());
            ps.setTimestamp(5, Timestamp.valueOf(event.getStartDate()));
            ps.setTimestamp(6, Timestamp.valueOf(event.getEndDate()));
            ps.setString(7, event.getEventStatus().name());
            ps.setInt(8, event.getEventId());

            return ps.executeUpdate() > 0;
        }
    }

    // Delete Event

    public boolean deleteEvent(int eventId) throws SQLException {

        if (eventId <= 0) {
            throw new IllegalArgumentException("Event ID must be positive");
        }

        String sql = """
                DELETE FROM events
                WHERE event_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, eventId);

            return ps.executeUpdate() > 0;
        }
    }

    // ResultSet Mapping

    private Event mapResultSetToEvent(ResultSet resultSet)
            throws SQLException {

        Integer eventId = resultSet.getInt("event_id");
        Integer venueId = resultSet.getInt("venue_id");

        String eventName = resultSet.getString("event_name");
        String description = resultSet.getString("description");

        EventType eventType = EventType.valueOf(
                resultSet.getString("event_type")
        );

        Timestamp startTimestamp = resultSet.getTimestamp("start_date");
        Timestamp endTimestamp = resultSet.getTimestamp("end_date");
        Timestamp createdTimestamp = resultSet.getTimestamp("created_at");

        LocalDateTime startDate = startTimestamp.toLocalDateTime();
        LocalDateTime endDate = endTimestamp.toLocalDateTime();
        LocalDateTime createdAt = createdTimestamp.toLocalDateTime();

        EventStatus eventStatus = EventStatus.valueOf(
                resultSet.getString("event_status")
        );

        return new Event(
                eventId,
                venueId,
                eventName,
                description,
                eventType,
                startDate,
                endDate,
                eventStatus,
                createdAt
        );
    }
}
